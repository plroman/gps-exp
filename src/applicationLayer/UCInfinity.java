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
    private SortedSet<ApplicationMessage> updates;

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
        this.clock++;
        broadcast(new ApplicationMessage(this.clock, this.self, update));
    }

    public Object query(Query input) {
        this.clock++;
        Object state = initialState;

        Iterator<ApplicationMessage> iterator = updates.iterator();
        while (iterator.hasNext()) {
            ApplicationMessage item = iterator.next();
            state = DataType.transition(state, item.getUpdate());
        }
        return DataType.generation(state, input);
    }

    // Expected to receive an ApplicationMessage = (clock, source, update)
    public void onReceive(Object msg) {
        if (!(msg instanceof ApplicationMessage)) {
            throw new RuntimeException("Error: " + this.getClass().getName()
                    + ".onReceive(): the message is not of the right class");
        }
        ApplicationMessage appMsg = (ApplicationMessage) msg;
        this.clock = Math.max(this.clock, appMsg.getClock());
        updates.add(appMsg);
    }

    /*
     * Private/Protected methods
     */

    private void broadcast(Object msg) {
        network.sendNewMessage(msg);
    }

}
