package blockchain;

import java.util.ArrayList;
import java.util.List;

import controls.SourceSetter;
import gossip.GossipAbstract;
import peersim.config.Configuration;

public class PMFMinerSetter extends SourceSetter {
    // Parameters from config file
    private static final String PAR_MINER_FILE = "minerFile";
    private static final String PAR_DELAY_FILE = "delayFile";
    private static String minerFile;
    private static String delayFile;

    private static List<Integer> generatedDelays;
    private static List<Integer> generatedSources;

    public PMFMinerSetter(String prefix) {
        super(prefix);
        minerFile = Configuration.getString(prefix + "." + PAR_MINER_FILE);
        delayFile = Configuration.getString(prefix + "." + PAR_DELAY_FILE);
    }

    /*
     * Implementation of interfaces
     */

    // Only executed at init time
    @Override
    public boolean execute() {
        generatedDelays = PMFHelper.sampleFromPMFFile("PMF delays", delayFile, getNumberSources(), false);
        generatedSources = PMFHelper.sampleFromPMFFile("PMF sources", minerFile, getNumberSources(), false);
        boolean result = super.execute();
        generatedDelays = null; // force garbage collection
        generatedSources = null; // force garbage collection
        return result;
    }

    /*
     * Private/Protected methods
     */

    // Select actual sources from the source pool
    @Override
    protected List<GossipAbstract> selectSources(List<GossipAbstract> sourcePool) {
        List<GossipAbstract> sources = new ArrayList<>();
        for (int s = 0; s < getNumberSources(); s++) {
            int r = generatedSources.get(s);
            sources.add(sourcePool.get(r));
        }
        return sources;
    }

    // Select rounds updates are being created at
    @Override
    protected List<Integer> selectRounds() {
        List<Integer> rounds = new ArrayList<>();
        int r = 0; // First update on first round
        for (int s = 0; s < getNumberSources(); s++) {
            rounds.add(r);
            r += generatedDelays.get(s);
        }
        return rounds;
    }
}
