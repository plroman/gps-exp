package controls;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

import applicationLayer.Update;
import gossip.GossipAbstract;
import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import utils.TupleUpdate;

public class SourceSetter implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocol";
    private static final String PAR_NUMBER_SOURCES = "sources";
    private static final String PAR_NUMBER_VARIABLES = "variables";
    private static final String PAR_DELAY = "delay";
    private static int protocolId;
    private static int numberSources;
    private static int numberVariables;
    private static double delay;


    public SourceSetter(String prefix) {
        protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        numberSources = Configuration.getInt(prefix + "." + PAR_NUMBER_SOURCES);
        numberVariables = Configuration.getInt(prefix + "." + PAR_NUMBER_VARIABLES);
        delay = Configuration.getDouble(prefix + "." + PAR_DELAY);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        // Have the nodes index shuffled, sources are picked randomly
        List<Integer> indexList = new ArrayList<>();
        for (int i = 0; i < Network.size(); i++) {
            indexList.add(i);
        }
        Collections.shuffle(indexList, CommonState.r);

        for (int i = 0; i < Network.size(); i++) {
            GossipAbstract ga = (GossipAbstract) Network.get(indexList.get(i))
                    .getProtocol(protocolId);

            // Create updates, UC-variable, every "delay" rounds
            // If there are more sources than variables, apply updates in a
            // round robin style (see % numberVariables)
            PriorityQueue<TupleUpdate> updates = new PriorityQueue<>();
            if (i < numberSources) {
                int round = (int) Math.floor(i * delay);
                int index = i % numberVariables;
                // random must be != 0
                Integer random = CommonState.r.nextInt();
                while (random == 0) random = CommonState.r.nextInt();

                Update update = new Update(random);
                updates.add(new TupleUpdate(round, index, update));
            }
            ga.setUpdates(updates);
        }

        // Continue the simulation
        return false;
    }

    /*
     * Getters & setters
     */

    public static int getNumberSources() {
        return numberSources;
    }

    public static int getNumberVariables() {
        return numberVariables;
    }
}
