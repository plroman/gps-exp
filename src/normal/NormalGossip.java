package normal;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

import others.MessageContent;
import others.UpdateMessage;
import peersim.cdsim.CDProtocol;
import peersim.config.Configuration;
import peersim.core.Linkable;
import peersim.core.Node;
import peersim.edsim.EDProtocol;
import peersim.transport.Transport;

public class NormalGossip implements CDProtocol, EDProtocol {
    // Parameters from config file
    private static final String PAR_TRANSPORT_ID = "transport";
    private static final String PAR_LINKABLE_ID = "linkable";
    private final int transportId;
    private final int linkableId;

    // Variables for the algorithm
    private boolean init;
    private Collection<Long> receivedMessages;
    private long sentOriginalMessagesCounter;

    // Peersim own internal stuff
    private int protocolId;
    private Node self;
    private Transport transport;
    private Linkable linkable;


    // Default constructor, used to create the first instance of this class, the
    // other instances are created by cloning
    public NormalGossip(String prefix) {
        this.transportId = Configuration.getPid(prefix + "." + PAR_TRANSPORT_ID);
        this.linkableId = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID);

        this.init = true;
        this.receivedMessages = factoryReceivedMessagesEmpty();
        this.sentOriginalMessagesCounter = 0;

        // These variables will be set later
        this.protocolId = -1;
        this.self = null;
        this.transport = null;
        this.linkable = null;
    }

    // Constructor by copy
    public NormalGossip(NormalGossip dolly) {
        this.transportId = dolly.transportId;
        this.linkableId = dolly.linkableId;

        this.init = dolly.init;
        this.receivedMessages = factoryReceivedMessages(dolly.receivedMessages);
        this.sentOriginalMessagesCounter = dolly.sentOriginalMessagesCounter;

        // These variables will be set later anyway
        this.self = dolly.self;
        this.protocolId = dolly.protocolId;
        this.transport = dolly.transport;
        this.linkable = dolly.linkable;
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new NormalGossip(this);
    }

    /*
     * Factories
     */

    private Collection<Long> factoryReceivedMessages(Collection<Long> dolly) {
        return new HashSet<>(dolly);
    }

    private Collection<Long> factoryReceivedMessagesEmpty() {
        return new HashSet<>(Collections.<Long> emptySet());
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public void nextCycle(Node node, int protocolId) {
        init(node, protocolId);
    }

    // On receive
    @Override
    public void processEvent(Node node, int protocolId, Object event) {
        UpdateMessage msg = (UpdateMessage) event;

        msg.incrementHop();
        long hash = msg.getSource().hashCode() + msg.getMessageId();

        // If first receipt, retransmit it
        if (!receivedMessages.contains(hash)) {
            System.out.println("\t" + self.getID() + "\t<- " + msg);
            receivedMessages.add(hash);
            msg.addToPath(self);
            gossip(msg);
        }
    }

    /*
     * Private methods
     */

    private void init(Node node, int protocolId) {
        if (init) {
            init = !init;

            self = node;
            this.protocolId = protocolId;
            transport = (Transport) node.getProtocol(transportId);
            linkable = (Linkable) node.getProtocol(linkableId);

            // Node 0 sends a message
            if (node.getID() == 0) {
                sendNewMessage(new MessageContent("0xdeadbeef"));
            }
        }
    }

    // Create a message from the given content, and gossip it
    private void sendNewMessage(MessageContent content) {
        UpdateMessage msg = new UpdateMessage(self, content);
        msg.setMessageId(sentOriginalMessagesCounter);
        sentOriginalMessagesCounter++;
        gossip(msg);
    }

    // Send the given message to all the neighbours
    private void gossip(UpdateMessage msg) {
        for (int i = 0; i < linkable.degree(); i++) {
            Node node = linkable.getNeighbor(i);
            // Duplicate the message so that different nodes have different
            // instances of the same message
            msg = new UpdateMessage(msg);
            transport.send(self, node, msg, protocolId);
        }
    }

}
