package others;

import peersim.config.Configuration;
import peersim.core.Node;
import peersim.edsim.EDSimulator;
import peersim.transport.Transport;

public class ReliableTransport implements Transport {
    // Parameters from the config file
    private static final String PAR_LATENCY = "latency";
    private final int latency;

    private long messageCounter;


    public ReliableTransport(String prefix) {
        this.latency = Configuration.getInt(prefix + "." + PAR_LATENCY);
        this.messageCounter = 0L;
    }

    // Constructor by copy
    public ReliableTransport(ReliableTransport dolly) {
        this.latency = dolly.latency;
        this.messageCounter = dolly.messageCounter;
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new ReliableTransport(this);
    }

    /*
     * Getters & setters
     */

    public long getMessageCounter() {
        return messageCounter;
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public void send(Node src, Node dest, Object msg, int pid) {
        messageCounter++;
        EDSimulator.add(latency, msg, dest, pid);
    }

    @Override
    public long getLatency(Node src, Node dest) {
        return latency;
    }

}
