package com.empresa.consensus.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "consenso")
public class ConsensusProperties {

    private int nodeId = 1;
    private int totalNodes = 7;
    private int electionTimeoutMs = 5000;
    private int voteTimeoutMs = 10000;
    private boolean byzantineEnabled = false;
    private String rabbitmqHost = "rabbitmq";
    private int rabbitmqPort = 5672;

    // Getters and Setters
    public int getNodeId() { return nodeId; }
    public void setNodeId(int nodeId) { this.nodeId = nodeId; }

    public int getTotalNodes() { return totalNodes; }
    public void setTotalNodes(int totalNodes) { this.totalNodes = totalNodes; }

    public int getElectionTimeoutMs() { return electionTimeoutMs; }
    public void setElectionTimeoutMs(int electionTimeoutMs) { this.electionTimeoutMs = electionTimeoutMs; }

    public int getVoteTimeoutMs() { return voteTimeoutMs; }
    public void setVoteTimeoutMs(int voteTimeoutMs) { this.voteTimeoutMs = voteTimeoutMs; }

    public boolean isByzantineEnabled() { return byzantineEnabled; }
    public void setByzantineEnabled(boolean byzantineEnabled) { this.byzantineEnabled = byzantineEnabled; }

    public String getRabbitmqHost() { return rabbitmqHost; }
    public void setRabbitmqHost(String rabbitmqHost) { this.rabbitmqHost = rabbitmqHost; }

    public int getRabbitmqPort() { return rabbitmqPort; }
    public void setRabbitmqPort(int rabbitmqPort) { this.rabbitmqPort = rabbitmqPort; }
}