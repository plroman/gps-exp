package gossip;

import others.NetworkMessage;
import peersim.core.Node;

public class SimpleGossip extends GossipAbstract {

    public SimpleGossip(String prefix) {
        super(prefix);
        setClasse(GossipAbstract.CLASS_SIMPLE);
    }

    // Constructor by copy
    public SimpleGossip(SimpleGossip dolly) {
        super(dolly);
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new SimpleGossip(this);
    }

    /*
     * Implementation of interfaces
     */

    // On receive
    @Override
    public void processEvent(Node node, int protocolId, Object event) {
        NetworkMessage msg = (NetworkMessage) event;

        // Update the number of times the message has been received
        long receivedCounter = updateReceivedMessages(msg);

        // Ignore if already received
        if (receivedCounter > 1) {
            return;
        }

        // The message is relevant, the node copies it for further dissemination
        msg = copyMessage(msg);

        // Deliver on first receipt
        deliver(msg);

        // Dissemination
        gossip(msg);
    }

}
