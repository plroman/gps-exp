package priority;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

import others.UpdateMessage;
import peersim.config.Configuration;
import peersim.core.Node;

public class PriorityGossipHop extends PriorityGossipAbstract {
    // Parameters from config file
    private static final String PAR_HOP_THRESHOLD_1 = "hopThreshold1";
    private static final String PAR_HOP_THRESHOLD_2 = "hopThreshold2";
    private final int hopThreshold1;
    private final int hopThreshold2;

    private Collection<Integer> receivedMessages;


    public PriorityGossipHop(String prefix) {
        super(prefix);
        this.hopThreshold1 = Configuration.getInt(prefix + "." + PAR_HOP_THRESHOLD_1);
        this.hopThreshold2 = Configuration.getInt(prefix + "." + PAR_HOP_THRESHOLD_2);
        this.receivedMessages = factoryReceivedMessagesEmpty();
    }

    // Constructor by copy
    public PriorityGossipHop(PriorityGossipHop dolly) {
        super(dolly);
        this.hopThreshold1 = dolly.hopThreshold1;
        this.hopThreshold2 = dolly.hopThreshold2;
        this.receivedMessages = factoryReceivedMessages(dolly.receivedMessages);
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new PriorityGossipHop(this);
    }

    /*
     * Factories
     */

    private Collection<Integer> factoryReceivedMessages(Collection<Integer> dolly) {
        return new HashSet<>(dolly);
    }

    private Collection<Integer> factoryReceivedMessagesEmpty() {
        return new HashSet<>(Collections.<Integer> emptySet());
    }

    /*
     * Implementation of interfaces
     */

    // On receive
    @Override
    public void processEvent(Node node, int protocolId, Object event) {
        UpdateMessage msg = (UpdateMessage) event;

        msg.incrementHop();
        int hash = msg.getSource().hashCode() + msg.getMessageId();

        // Ignore if already received
        if (receivedMessages.contains(hash)) {
            return;
        }

        // Deliver on first receipt
        deliver(msg);
        receivedMessages.add(hash);

        // Disseminate the message
        msg.addToPath(self);
        if (msg.getHop() <= hopThreshold1) {
            // Send to primary if new message
            gossip(msg, neighboursP);
        } else if (msg.getHop() <= hopThreshold2) {
            // Send to primary & secondary if older message
            gossip(msg, neighboursPS);
        } else {
            // Send to secondary if old message
            gossip(msg, neighboursS);
        }
    }

}
