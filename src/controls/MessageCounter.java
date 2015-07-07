package controls;

import others.ReliableTransport;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;

public class MessageCounter implements Control {
    // Parameters from config file
    private static final String PAR_MAX_MSG = "maxMsg";
    private static final String PAR_PROTOCOL_ID = "protocolId";
    private final long maxMessages;
    private final int protocolId;

    private long messagesThisRound;
    private long messagesThisRun;


    public MessageCounter(String prefix) {
        // If a negative value is used in the config file for maxMessages,
        // then the mechanism is desactivated
        long tmpMax = Configuration.getLong(prefix + "." + PAR_MAX_MSG);
        if (tmpMax < 0) {
            tmpMax = Long.MAX_VALUE;
        }
        this.maxMessages = tmpMax;
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.messagesThisRound = 0;
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        long messagesThisRun = 0;

        for (int i = 0; i < Network.size(); i++) {
            ReliableTransport rt = (ReliableTransport) Network.get(i).
                    getProtocol(protocolId);

            // Each node keeps the total number of messages sent
            messagesThisRun += rt.getMessageCounter();
        }

        // Current round = total - previous round
        this.messagesThisRound = messagesThisRun - this.messagesThisRound;
        this.messagesThisRun = messagesThisRun;

        // Stop the execution if too many messages
        if (messagesThisRun > maxMessages) {
            System.out.println("Simulation aborted, too many messages: "
                    + messagesThisRun + " / " + maxMessages);
            return true;
        }

        // Print some end stats
        theEndIsNear();

        // Continue the simulation
        return false;
    }

    /*
     * Private methods
     */

    private void theEndIsNear() {
        // Need to find a better way of knowing the end (THE END IS NEAR)
        if (CommonState.getTime() == CommonState.getEndTime() - 1) {
            System.out.println("Simulation ended:");
            System.out.println("    - network size: " + Network.size());
            System.out.println("    - number of messages: " + messagesThisRun);
        }
    }

}
