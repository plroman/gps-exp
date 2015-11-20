package others;

import peersim.config.Configuration;
import peersim.core.Node;
import peersim.edsim.EDSimulator;
import peersim.transport.Transport;

public class ReliableTransport implements Transport {
    // Parameters from the config file
    private static final String PAR_LATENCY = "latency";
    private static int latency;


    public ReliableTransport(String prefix) {
        latency = Configuration.getInt(prefix + "." + PAR_LATENCY);
    }

    // Constructor by copy
    public ReliableTransport(ReliableTransport dolly) {
    }

    // Redefine clone() to have proper collection cloning and no exception
    @Override
    public Object clone() {
        return new ReliableTransport(this);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public void send(Node src, Node dest, Object msg, int pid) {
        EDSimulator.add(latency, msg, dest, pid);
    }

    /*
     * Getters & setters
     */

    public long getLatency(Node src, Node dest) {
        return latency;
    }

}
