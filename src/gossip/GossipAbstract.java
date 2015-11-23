package gossip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;

import applicationLayer.PairAppMessageIndex;
import applicationLayer.UCInfinity;
import applicationLayer.UCZero;
import applicationLayer.UCk;
import applicationLayer.UCObject;
import others.IncrementableCounter;
import others.NeighboursLinkable;
import others.NetworkMessage;
import others.TupleUpdate;
import peersim.cdsim.CDProtocol;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Node;
import peersim.edsim.EDProtocol;
import peersim.transport.Transport;

public abstract class GossipAbstract implements CDProtocol, EDProtocol {
    // Parameters from config file
    private static final String PAR_TRANSPORT_ID = "transport";
    private static final String PAR_LINKABLE_ID_P = "linkableP";
    private static final String PAR_FANOUT = "fanout";
    private static final String PAR_NUMBER_VARIABLES = "variables";
    private static int transportId;
    private static int linkableIdP;
    private static int fanout;
    private static int numberVariables;

    // Variables for the algorithm
    private boolean init;
    private long messagesSentAsSourceCounter;
    private long messagesSentCounter;
    private Map<Long, IncrementableCounter> receivedMessages;

    // Peersim own internal stuff
    private int protocolId;
    private Node self;
    private Transport transport;
    private NeighboursLinkable neighboursP;

    // Application layer: consistent-ish object
    private List<UCObject> replicatedDatas;
    // Contains a list of updates to apply on the specified round
    private PriorityQueue<TupleUpdate> updates;
    private Object initialState;


    // Default constructor, used to create the first instance of this class, the
    // other instances are created by cloning
    protected GossipAbstract(String prefix) {
        // Static variables
        transportId = Configuration.getPid(prefix + "." + PAR_TRANSPORT_ID);
        linkableIdP = Configuration.getPid(prefix + "." + PAR_LINKABLE_ID_P);
        fanout = Configuration.getInt(prefix + "." + PAR_FANOUT);
        numberVariables = Configuration.getInt(prefix + "." + PAR_NUMBER_VARIABLES);

        // Local variables
        this.init = true;
        this.messagesSentAsSourceCounter = 0;
        this.messagesSentCounter = 0;
        this.receivedMessages = factoryReceivedMessagesEmpty();
        this.initialState = 0;

        // These variables will be set later
        this.protocolId = -1;
        this.self = null;
        this.transport = null;
        this.neighboursP = null;
        this.replicatedDatas = null;
        this.updates = null;
    }

    // Constructor by copy
    protected GossipAbstract(GossipAbstract dolly) {
        // Local variables
        this.init = dolly.init;
        this.messagesSentAsSourceCounter = dolly.messagesSentAsSourceCounter;
        this.messagesSentCounter = dolly.messagesSentCounter;
        this.receivedMessages = factoryReceivedMessages(dolly.receivedMessages);
        this.initialState = dolly.initialState;

        // Bad cloning but not important, these variables will be set later
        this.protocolId = dolly.protocolId;
        this.self = dolly.self;
        this.transport = dolly.transport;
        this.neighboursP = dolly.neighboursP;
        this.replicatedDatas = dolly.replicatedDatas;
        this.updates = dolly.updates;
    }

    // Redefine clone() to have no compilation error
    @Override
    public abstract Object clone();

    /*
     * Factories
     */

    private Map<Long, IncrementableCounter> factoryReceivedMessages(Map<Long, IncrementableCounter> dolly) {
        return new HashMap<>(dolly);
    }

    private Map<Long, IncrementableCounter> factoryReceivedMessagesEmpty() {
        return factoryReceivedMessages(Collections.<Long, IncrementableCounter> emptyMap());
    }

    /*
     * Implementation of interfaces
     */

    // Called by the scheduler every cycle
    @Override
    public void nextCycle(Node node, int protocolId) {
        if (init) {
            init = !init;
            init(node, protocolId);
        }

        // Apply updates of the current round
        TupleUpdate item = updates.peek();
        while (item != null && item.getRound() <= CommonState.getIntTime()) {
            replicatedDatas.get(item.getIndex()).update(item.getUpdate());
            // Remove the update from the queue
            updates.remove();
            // Prepare for next iteration
            item = updates.peek();
        }
    }

    // On receive
    @Override
    public abstract void processEvent(Node node, int protocolId, Object event);

    /*
     * Private/Protected methods
     */

    // Some initialisation needed on the first round
    protected void init(Node node, int protocolId) {
        self = node;
        this.protocolId = protocolId;
        transport = (Transport) node.getProtocol(transportId);
        neighboursP = (NeighboursLinkable) node.getProtocol(linkableIdP);

        // Initialize the UC-variables on each node
        replicatedDatas = new ArrayList<>();
        for (int i = 0; i < numberVariables; i++) {
            UCObject data;
            data = new UCInfinity(self.getID(), i, this, initialState);
            // data = new UCZero(self.getID(), i, this, initialState); // TODO
            // data = new UCk(self.getID(), i, this, initialState, 10); // TODO
            replicatedDatas.add(data);
        }
    }

    // Create a message from the given content, and gossip it
    public void sendNewMessage(Object content) {
        NetworkMessage msg = new NetworkMessage(self, content);
        msg.setMessageId(messagesSentAsSourceCounter);
        messagesSentAsSourceCounter++;

        // Add it to the received messages set, to not disseminate it again when
        // received from another node
        updateReceivedMessages(msg);
        gossip(msg, neighboursP);
        deliver(msg);
    }

    // Copy a message and update it with the current node's infos
    protected NetworkMessage copyMessage(NetworkMessage msg) {
        // Each receiving node will have the same message instance (to save space)
        // and they duplicate the message only if they gossip it
        // NOTE: check that no node modify messages before copying them
        msg = new NetworkMessage(msg);

        // Update message path and hop counter
        msg.incrementHop();
        msg.addToPath(self);

        return msg;
    }

    // Send the given message to "fanout" nodes in the given neighbours with given tag
    protected void gossip(NetworkMessage msg, NeighboursLinkable neighbours, int tag) {
        msg.setTag(tag);

        // Pick "fanout" nodes randomly from the RPS view by shuffling the view
        // and taking the firsts "fanout" nodes from it
        neighbours.shuffle();
        for (int i = 0; i < fanout && i < neighbours.getSize(); i++) {
            messagesSentCounter++;
            transport.send(self, neighbours.getNeighbor(i), msg, protocolId);
        }
    }

    // Send the given message to "fanout" nodes in the given neighbours with default tag
    protected void gossip(NetworkMessage msg, NeighboursLinkable neighbours) {
        gossip(msg, neighbours, NetworkMessage.TAG_NONE);
    }

    // Send the given message to "fanout" nodes in the default neighbours
    protected void gossip(NetworkMessage msg) {
        gossip(msg, neighboursP);
    }

    // Increment by 1 the number of times a message has been received
    protected long updateReceivedMessages(NetworkMessage msg) {
        long hash = Objects.hash(msg.getSource(), msg.getMessageId());

        IncrementableCounter counter;
        if (receivedMessages.containsKey(hash)) {
            counter = receivedMessages.get(hash);
            counter.increment();
        } else {
            counter = new IncrementableCounter();
            receivedMessages.put(hash, counter);
        }
        return counter.getValue();
    }

    // Deliver the message to the application (or print to debug)
    protected void deliver(NetworkMessage msg) {
        if (! (msg.getContent() instanceof PairAppMessageIndex)) {
            throw new RuntimeException("Error: " + this.getClass().getName()
                    + ".deliver(): the message is not of the right class");
        }
        PairAppMessageIndex pair = (PairAppMessageIndex) msg.getContent();
        replicatedDatas.get(pair.getIndex()).onReceive(pair.getAppMessage());

        // NOTE: comment to debug
        if (true) return;

        String out = "\tRound: " + CommonState.getIntTime() +
                "\t" + self.getID() + "\t<- " + msg;

        if (this instanceof PriorityGossipAbstract) {
            PriorityGossipAbstract pga = (PriorityGossipAbstract) this;
            out += "\t" + ((pga.isPrimary())? "isPrimary":"isSecondary");
        }

        System.out.println(out);
    }

    /*
     * Getters & setters
     */

    protected int getTransportId() {
        return transportId;
    }

    protected int getLinkableIdP() {
        return linkableIdP;
    }

    protected NeighboursLinkable getNeighboursP() {
        return neighboursP;
    }

    public long getNumberOfMessagesSent() {
        return messagesSentCounter;
    }

    public long getNumberOfMessagesReceived() {
        long out = 0;
        for (IncrementableCounter v: receivedMessages.values()) {
            out += v.getValue();
        }
        return out;
    }

    public long getNumberOfDifferentMessagesReceived() {
        return receivedMessages.size();
    }

    public long getNumberOfMessagesSentAsSource() {
        return messagesSentAsSourceCounter;
    }

    public List<UCObject> getReplicatedDatas() {
        return replicatedDatas;
    }

    public void setUpdates(PriorityQueue<TupleUpdate> updates) {
        this.updates = updates;
    }

}
