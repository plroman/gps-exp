package applicationLayer;

import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;

import gossip.GossipAbstract;

// Algorithm 1: UC[infinity], algorithm from Matthieu Perrin 2015-04-14
// Tried to stick to the algo and variables' names
public class UCInfinity implements UpdateConsistentObject {
    private Object initialState;
    private long clock;
    private SortedSet<MessageUpdate> updates;

    private long self;
    private GossipAbstract network;


    public UCInfinity(long id, GossipAbstract network, Object initialState) {
        this.self = id;
        this.network = network;
        this.initialState = initialState;

        this.clock = 0;
        this.updates = new TreeSet<>();
    }

    /*
     * Implementation of interfaces
     */

    public void update(Update update) {
        clock++;
        broadcast(new MessageUpdate(clock, self, update));
    }

    public Object query(Query input) {
        clock++;
        Object state = initialState;

        Iterator<MessageUpdate> iterator = updates.iterator();
        while (iterator.hasNext()) {
            MessageUpdate item = iterator.next();
            state = DataType.transition(state, item.getUpdate());
        }
        return DataType.generation(state, input);
    }

    public void onReceive(Object msg) {
        if (msg instanceof MessageUpdate) {
            onReceiveMessage((MessageUpdate) msg);
        } else {
            throw new RuntimeException("Error: " + this.getClass().getName()
                    + ".onReceive(): the message is not of the right class");
        }
    }

    /*
     * Private/Protected methods
     */

    private void broadcast(Object msg) {
        network.sendNewMessage(msg);
    }

    // Expected to receive: (clock, source, update)
    private void onReceiveMessage(MessageUpdate msg) {
        clock = Math.max(clock, msg.getClock());
        updates.add(msg);
    }

}
