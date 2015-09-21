package applicationLayer;

import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;

import gossip.GossipAbstract;
import peersim.core.Network;

// Algorithm 2: UC[0], algorithm from Matthieu Perrin 2015-04-14
public class UCZero implements UpdateConsistentObject {
    private Object state;
    private long[] clocks;
    private long leader;
    private SortedSet<ApplicationMessage> pendings;

    private long self;
    private int selfInt;
    private GossipAbstract network;


    public UCZero(long id, GossipAbstract network, Object initialState) {
        this.self = id;
        this.selfInt = (int) id;
        this.network = network;
        this.state = initialState;

        // clocks <-_[0, .., 0]
        this.clocks = new long[Network.size()];
        for (int i = 0; i < Network.size(); i++) {
            this.clocks[i] = 0;
        }
        this.leader = self;
        this.pendings = new TreeSet<>();
    }

    /*
     * Implementation of interfaces
     */

    public void update(Update update) {
        clocks[selfInt]++;
        broadcast(new ApplicationMessage(clocks[selfInt], self, update));
    }

    public Object query(Query input) {
        return DataType.generation(state, input);
    }

    public void onReceive(Object msg) {
        if (msg instanceof ApplicationMessage) {
            onReceiveMessage1((ApplicationMessage) msg);
        } else if (msg instanceof ApplicationMessage2) {
            onReceiveMessage2((ApplicationMessage2) msg);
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

    // Expected to receive an ApplicationMessage = (clock, source, update)
    private void onReceiveMessage1(ApplicationMessage msg) {
        if (msg.getClock() > clocks[msg.getSourceInt()]) {
            pendings.add(msg);
        }

        Iterator<ApplicationMessage> iterator = pendings.iterator();
        while (iterator.hasNext()) {
            ApplicationMessage item = iterator.next();

            // FIFO-deliver messages
            if (msg.getClock() == clocks[msg.getSourceInt()] + 1) {
                // Apply the update and remove it from the pendings set
                iterator.remove();
                clocks[msg.getSourceInt()] = msg.getClock();
                state = DataType.transition(state, msg.getUpdate());
                leader = self;

                broadcast(new ApplicationMessage2(clocks, self, state));
            }
        }
    }

    // Expected to receive an ApplicationMessage2 = (clocks[], source, state)
    private void onReceiveMessage2(ApplicationMessage2 msg) {
        long[] cl = msg.getClocks();
        long j = msg.getSource();
        int jInt = msg.getSourceInt();
        Object s = msg.getState();

        // not (j < leader)
        if (j >= leader) {
            return;
        }

        // not (\forall k, clock[k] <= cl[k])
        for (int k = 0; k < clocks.length; k++) {
            if (clocks[k] > cl[k]) {
                return;
            }
        }

        // j becomes the new leader
        leader = j;
        clocks = cl;
        state = s;

        // drop out-of-date non-delivered messages
        Iterator<ApplicationMessage> iterator = pendings.iterator();
        while (iterator.hasNext()) {
            ApplicationMessage item = iterator.next();
            if (item.getClock() <= clocks[jInt]) {
                iterator.remove();
            }
        }
    }

}
