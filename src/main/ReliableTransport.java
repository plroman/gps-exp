package main;

import peersim.config.Configuration;
import peersim.core.Node;
import peersim.edsim.EDSimulator;
import peersim.transport.Transport;

// TODO: can be replaced with UniformRandomTransport and the good parameters
public class ReliableTransport implements Transport {
	private static int msgCounter = 0;

	// Parameters from the config file
	private static final String PAR_LATENCY = "latency";
	private int latency;

	public ReliableTransport(String prefix) {
		latency = Configuration.getInt(prefix + "." + PAR_LATENCY);
	}

	// Redefine clone() so it can't throw exceptions
	@Override
	public Object clone() {
		Object dolly = null;
		try {
			dolly = super.clone();
		} catch (CloneNotSupportedException e) {
			throw new RuntimeException(e);
		}
		return dolly;
	}

	@Override
	public long getLatency(Node src, Node dest) {
		return latency;
	}

	@Override
	public void send(Node src, Node dest, Object msg, int pid) {
		msgCounter++;
		EDSimulator.add(latency, msg, dest, pid);
	}

}
