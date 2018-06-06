# GPS/UPS simulation code

### Description
This repository contains the code, the helper scripts and the results used in the [Gossip Primary-Secondary paper](https://hal.inria.fr/hal-01344138).

The code relies on the [PeerSim](http://peersim.sourceforge.net/) Peer-to-Peer simulator.

### Installation
The java libraries for PeerSim 1.0.5 are in `lib/` (I know I shouldn't have pushed them but too late, feel free to verify the checksums).

The helper scripts written in python3 need the [pandas](http://pandas.pydata.org/pandas-docs/stable/install.html#installing-pandas) library to aggregate the results, please follow its [installation guide](https://pandas.pydata.org/pandas-docs/stable/install.html).

### Execution
Generating all the plots used in the papers can be done by running the helper scripts, with their default parameters, in the given order:
```
resDir=TODO
bin/01_generate_all.sh ${resDir} [optional arguments from bin/generate_cfg.py]
bin/02_run_all.py --compile ${resDir}/*cfg
bin/03_post_runs.sh ${resDir}
```
**Warning**: simulations performed with the default network size of 1 million nodes take between 10 and 20 GiB of RAM per thread, you can choose the number of threads to use in `bin/02_run_all.py` (a thread is dedicated to a simulation run).

Alternatively, you can use a smaller network size by using the option `--nodes N` when generating the config files. For instance, a simulation run with `N = 10000` takes 10 seconds on my laptop.

Debugging can done via an already generated config file:
```
bin/compile.sh && bin/run.sh debug.cfg
```

### Files
* `bin/` contains the helper scripts written in bash and python3 that can compile the code, run the simulator in parallel, aggregate the results and generate the plots
* `lib/` contains the jar used by PeerSim (alongside a now unused sqlite library)
* `results/` contains all the plots obtained throughout this project life
* `src/` contains the code run on the PeerSim framework

### Figures
A copy of the plots used for the published paper is stored in this repository:

* Fig 5a: obtained from the points in Fig 5b and 5c
* Fig 5b: `results/015_dissemination_secondary/minConsistencies_gps.pdf`
* Fig 5c: `results/015_dissemination_secondary/latencies_gps.pdf`
* Fig 6a: `results/015_dissemination_secondary/consistencies_gps_0.1d.pdf`
* Fig 6b: `results/015_dissemination_secondary/consistencies_gps_0.01d.pdf`
* Fig 6c: `results/015_dissemination_secondary/consistencies_gps_0.001d.pdf`
* Fig 7a: `results/015_dissemination_secondary/dissemination_gps_0.1d.pdf`
* Fig 7b: `results/015_dissemination_secondary/dissemination_gps_0.01d.pdf`
* Fig 7c: `results/015_dissemination_secondary/dissemination_gps_0.001d.pdf`

### Code architecture
The code is separated in four packages:

* `applicationLayer` contains the message queues implementing Update Consistency, `UCInfinity` is used in this paper since it is the simplest UC algorithm and since memory is not an issue for our experiments
* `controls` mainly contains the initializers and observers
* `gossip` contains the network layer of the simulation with three main classes:
    * `UniformGossip` is a classic Infect & Die gossip, it serves as our baseline
    * `PriorityGossipDuplicate` is our contribution protocol, it uses the number of duplica of a message *m* received by *n* to decide which class of nodes *n* should gossip *m* to
    * `PriorityGossipHop` is an unused protocol in the paper, it uses the number of hop of a message to determine which class of node should receive it
* `utils` contains various classes that do not fit in the three other categories

**Note**: in PeerSim, only the network layer can generate events; whereas for our experiments, we want the application layer to generate events (to simulate user inputs). To do so, the generated network events are passed to the application layer as if they were user inputs, and the reception of such events by the application triggers the broadcasting process of the updates, which starts the simulation.
