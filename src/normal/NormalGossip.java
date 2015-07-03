package normal;

import others.UpdateMessage;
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

    @Override
    public void nextCycle(Node node, int protocolId) {
        if (init) {
            init = !init;
            init(node, protocolId);
        }
    }

    // On receive
    @Override
    public void processEvent(Node node, int protocolId, Object event) {
        UpdateMessage msg = (UpdateMessage) event;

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
        msg.addToPath(self);
        gossip(msg);
    }

    /*
     * Private methods
     */

    @Override
    protected void init(Node node, int protocolId) {
        // Initialise other stuff and send the initial message
        super.init(node, protocolId);
    }

    // TODO: put it in parent class
    // Deliver the message to the application (simply print for now)
    protected void deliver(UpdateMessage msg) {
        System.out.println("\t" + self.getID() + "\t<- " + msg);
    }

}
