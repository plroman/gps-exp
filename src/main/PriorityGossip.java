package main;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

import peersim.cdsim.CDProtocol;
import peersim.config.Configuration;
import peersim.config.FastConfig;
import peersim.core.CommonState;
import peersim.core.Linkable;
import peersim.core.Node;
import peersim.edsim.EDProtocol;
import peersim.transport.Transport;

public class PriorityGossip implements CDProtocol, EDProtocol {	
	private static int messageCounter = 0;

	// Parameters from config file
	private static final String PAR_FANOUT = "fanout";
	private int fanout;

	// Variables for the algorithm
	private boolean init;
	private Collection<Node> neighbours;
	private Collection<Integer> receivedMessages;
	private int sentMessagesCounter;

	// Peersim own internal stuff
	private Node self;
	private int pid;	
	private Transport transport;


	// Default constructor, used to create the first instance of this class, the
	// other instances are created by cloning
	public PriorityGossip(String prefix) {
		this.fanout = Configuration.getInt(prefix + "." + PAR_FANOUT);

		this.init = true;
		this.neighbours = factoryNeighbours(Collections.<Node> emptySet());
		this.receivedMessages = factoryReceivedMessages(Collections.<Integer> emptySet());
		this.sentMessagesCounter = 0;

		this.self = null;
		this.pid = -1;
		this.transport = null;
	}

	// Constructor by copy
	public PriorityGossip(PriorityGossip dolly) {
		this.fanout = dolly.fanout;

		this.init = dolly.init;
		this.neighbours = factoryNeighbours(dolly.neighbours);
		this.receivedMessages = factoryReceivedMessages(dolly.receivedMessages);
		this.sentMessagesCounter= dolly.sentMessagesCounter;

		this.self = dolly.self;
		this.pid = dolly.pid;
		this.transport = dolly.transport;
	}

	// Redefine clone() to have proper collection cloning and no exception
	@Override
	public Object clone() {
		return new PriorityGossip(this);
	}

	private Collection<Node> factoryNeighbours(Collection<Node> dolly) {
		return new HashSet<>(dolly);
	}

	private Collection<Integer> factoryReceivedMessages(Collection<Integer> dolly) {
		return new HashSet<>(dolly);
	}

	@Override
	public void nextCycle(Node node, int pid) {
		// TODO: put init in a proper initializer
		if (init) {
			init = false;

			this.self = node;
			this.pid = pid;	
			Linkable linkable = (Linkable) node.getProtocol(
					FastConfig.getLinkable(pid));
			this.transport = (Transport) node.getProtocol(
					FastConfig.getTransport(pid));

			// Fill the neighbours set
			// TODO: links need to be bidirectional
			for (int i = 0; i < fanout; i++) {
				int randomInt = CommonState.r.nextInt(linkable.degree());
				Node peer = linkable.getNeighbor(randomInt);
				neighbours.add(peer);
			}

			if (node.getID() == 0) {
				UpdateMessage msg = new UpdateMessage(self, -2);
				msg.setMessageId(sentMessagesCounter);
				gossip(msg);
			}
		}
	}

	@Override
	public void processEvent(Node node, int pid, Object event) {
		UpdateMessage msg = (UpdateMessage) event;

		msg.incrementHop();
		int hash = msg.getSource().hashCode() + msg.getMessageId();

		if (!receivedMessages.contains(hash)) {
			System.out.println("\t" + self.getID() + "\t<- " + msg);
			receivedMessages.add(hash);
			msg.addToPath(self);
			gossip(msg);
		}
	}

	/*
	 * Private methods
	 */

	// Send the given message to all the neighbours
	private void gossip(UpdateMessage msg) {
		for (Node node: neighbours) {
			sentMessagesCounter++;
			msg = new UpdateMessage(msg);
			transport.send(self, node, msg, pid);
			messageCounter++;
			if (messageCounter > 10E5) {
				throw new RuntimeException("Too many messages");
			}
			//			System.out.println(msg + " -> " + node.getID());
		}
	}

}
