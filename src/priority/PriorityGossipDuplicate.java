package priority;

import others.UpdateMessage;
import peersim.core.Node;

public class PriorityGossipDuplicate extends PriorityGossipAbstract {

    public PriorityGossipDuplicate(String prefix) {
        super(prefix);
    }

    // Constructor by copy
    public PriorityGossipDuplicate(PriorityGossipDuplicate dolly) {
        super(dolly);
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new PriorityGossipDuplicate(this);
    }

    /*
     * Implementation of interfaces
     */

    // On receive
    @Override
    public void processEvent(Node node, int pid, Object event) {
        UpdateMessage msg = (UpdateMessage) event;

        // Update the number of times the message has been received
        long receivedCounter = updateReceivedMessages(msg);
        msg.incrementHop();

        // Ignore too old messages
        if (receivedCounter > 2) {
            return;
        }

        // Deliver on first receipt
        if (receivedCounter == 1) {
            deliver(msg);
        }

        // Disseminate the message
        msg.addToPath(self);
        if (receivedCounter == 1) {
            // Send to primary if new message
            gossip(msg, neighboursP);
        } else if (receivedCounter == 2) {
            // Send to secondary if old message
            gossip(msg, neighboursS);
        }
    }

}
