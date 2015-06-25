package main;

import peersim.config.Configuration;
import peersim.core.Control;
import peersim.core.Network;

public class MessageCounterControl implements Control {
	// Parameters from config file
	private static final String PAR_PID = "pid";
	private static final String PAR_MAXMSG = "maxmsg";
	private final int pid;
	private final int maxMessages;

	private int messagesThisRound;

	public MessageCounterControl(String prefix) {
		this.pid = Configuration.getPid(prefix + "." + PAR_PID);
		this.maxMessages = Configuration.getInt(prefix + "." + PAR_MAXMSG);

		this.messagesThisRound = 0;
	}

	@Override
	public boolean execute() {
		int messagesThisRun = 0;

		for (int i = 0; i < Network.size(); i++) {
			ReliableTransport rt = (ReliableTransport) Network.get(i).
					getProtocol(pid);

			// Each node keeps the total number of messages sent
			messagesThisRun += rt.getMessageCounter();
		}

		// Current round = total - previous round
		messagesThisRound = messagesThisRun - messagesThisRound;

		// Stop the execution if too many messages
		if (messagesThisRun > maxMessages) {
			System.out.println("Simulation aborted, too many messages: "
					+ messagesThisRun + " / " + maxMessages);

			return true;
		}

		return false;
	}

}
