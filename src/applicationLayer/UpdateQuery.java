package applicationLayer;

import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;

import gossip.GossipAbstract;

// Algorithm 1: UC[infinity], algorithm from Matthieu Perrin 2015-04-14
// Tried to stick to the algo and variables' names
public class UpdateQuery implements UpdateConsistentObject {
    private long clock;
    private SortedSet<ApplicationMessage> updates;
    private DataType initialState; // TODO: constructor parameter?

    private long self;
    private GossipAbstract network;


    public UpdateQuery(long id, GossipAbstract network) {
        this.self = id;
        this.network = network;

        this.clock = 0;
        this.updates = new TreeSet<>();
        this.initialState = null;
    }

    /*
     * Implementation of interfaces
     */

    public void update(Update update) {
        this.clock++;
        broadcast(this.clock, this.self, update);
    }

    public DataType query(Query input) {
        this.clock++;
        DataType state = initialState;

        Iterator<ApplicationMessage> iterator = updates.iterator();
        while (iterator.hasNext()) {
            ApplicationMessage item = iterator.next();
            state = transition(state, item.getUpdate());
        }
        return generation(state, input);
    }

    // Expected to receive an ApplicationMessage = (clock, source, update)
    public void onReceive(Object objMsg) {
        if (!(objMsg instanceof ApplicationMessage)) {
            throw new RuntimeException("Error: " + this.getClass().getName()
                    + ".onReceive(): the message is not of the right class");
        }
        ApplicationMessage msg = (ApplicationMessage) objMsg;
        this.clock = Math.max(this.clock, msg.getClock());
        updates.add(msg);
    }

    /*
     * Private/Protected methods
     */

    private void broadcast(long clock, long source, Update update) {
        ApplicationMessage msg = new ApplicationMessage(clock, source, update);
        network.sendNewMessage(msg);
    }

    // T: S x U -> S
    private static DataType transition(DataType state, Update update) {
        return update.getNewValue();
    }

    // G: S x Qi -> Qo
    private static DataType generation(DataType state, Query input) {
        return state;
    }
}
