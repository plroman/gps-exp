package applicationLayer;

import gossip.GossipAbstract;

public abstract class UCAbstract implements UCObject {
    // Node id
    private long self;
    private int selfInt;
    // Index in the data array
    private int dataIndex;
    // Network layer
    private GossipAbstract network;


    public UCAbstract(long id, int dataIndex, GossipAbstract network) {
        this.self = id;
        this.selfInt = (int) self;
        this.dataIndex = dataIndex;
        this.network = network;
    }

    /*
     * Private/Protected methods
     */

    protected void broadcast(Object msg) {
        network.sendNewMessage(new PairAppMessageIndex(dataIndex, msg));
    }

    /*
     * Getters & setters
     */

    public long getSelf() {
        return self;
    }

    public int getSelfInt() {
        return selfInt;
    }

}
