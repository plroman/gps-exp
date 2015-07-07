package controls;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import peersim.config.Configuration;
import peersim.core.CommonState;
import peersim.core.Control;
import peersim.core.Network;
import priority.PriorityGossipAbstract;

public class PrimarySetter implements Control {
    // Parameters from config file
    private static final String PAR_PROTOCOL_ID = "protocolId";
    private static final String PAR_DENSITY = "density";
    private final int protocolId;
    private final double density;


    public PrimarySetter(String prefix) {
        this.protocolId = Configuration.getPid(prefix + "." + PAR_PROTOCOL_ID);
        this.density = Configuration.getDouble(prefix + "." + PAR_DENSITY);
    }

    /*
     * Implementation of interfaces
     */

    @Override
    public boolean execute() {
        // Have the nodes index shuffled
        List<Integer> indexList = new ArrayList<>();
        for (int i = 0; i < Network.size(); i++) {
            indexList.add(i);
        }
        Collections.shuffle(indexList, CommonState.r);

        // Set the first ratioP nodes of the shuffled index list as primary and
        // the remaining as secondary
        int ratioP = (int) Math.round(density * Network.size());
        for (int j = 0; j < ratioP; j++) {
            PriorityGossipAbstract pga = (PriorityGossipAbstract)
                    Network.get(indexList.get(j)).getProtocol(protocolId);
            pga.setPrimary(true);
        }
        for (int j = ratioP; j < Network.size(); j++) {
            PriorityGossipAbstract pga = (PriorityGossipAbstract)
                    Network.get(indexList.get(j)).getProtocol(protocolId);
            pga.setPrimary(false);
        }

        // Continue the simulation
        return false;
    }

}
