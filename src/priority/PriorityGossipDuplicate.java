package priority;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import others.UpdateMessage;
import peersim.core.Node;

public class PriorityGossipDuplicate extends PriorityGossipAbstract {
    private Map<Integer, Integer> receivedMessagesMap;

    public PriorityGossipDuplicate(String prefix) {
        super(prefix);
        this.receivedMessagesMap = factoryReceivedMessagesEmpty();
    }

    // Constructor by copy
    public PriorityGossipDuplicate(PriorityGossipDuplicate dolly) {
        super(dolly);
        this.receivedMessagesMap = factoryReceivedMessages(dolly.receivedMessagesMap);
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new PriorityGossipDuplicate(this);
    }

    /*
     * Factories
     */

    private Map<Integer,Integer> factoryReceivedMessages(Map<Integer,Integer> dolly) {
        return new HashMap<>(dolly);
    }

    private Map<Integer,Integer> factoryReceivedMessagesEmpty() {
        return new HashMap<>(Collections.<Integer,Integer> emptyMap());
    }

    /*
     * Implementation of interfaces
     */

    // On receive
    @Override
    public void processEvent(Node node, int pid, Object event) {
        UpdateMessage msg = (UpdateMessage) event;

        msg.incrementHop();
        int hash = msg.getSource().hashCode() + msg.getMessageId();

        // Update the number of times a message has been received
        int receivedCounter;
        if (receivedMessagesMap.containsKey(hash)) {
            receivedCounter = receivedMessagesMap.get(hash);
        } else {
            receivedCounter = 0;
        }
        receivedCounter++;
        receivedMessagesMap.put(hash, receivedCounter);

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
