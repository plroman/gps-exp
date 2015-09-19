package gossip;

import others.NetworkMessage;
import peersim.core.Node;

public class NormalGossip extends GossipAbstract {

    public NormalGossip(String prefix) {
        super(prefix);
    }

    // Constructor by copy
    public NormalGossip(NormalGossip dolly) {
        super(dolly);
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new NormalGossip(this);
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
        msg.incrementHop();

        // Ignore if already received
        if (receivedCounter > 1) {
            return;
        }

        // Deliver on first receipt
        deliver(msg);

        // Disseminate the message
        addSelfToMsgPath(msg);
        gossip(msg);
    }

}
