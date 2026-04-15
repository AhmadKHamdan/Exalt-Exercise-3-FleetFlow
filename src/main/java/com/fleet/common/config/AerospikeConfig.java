package com.fleet.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.aerospike.client.AerospikeClient;
import com.aerospike.client.Host;
import com.aerospike.client.async.EventPolicy;
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.policy.ClientPolicy;
import com.aerospike.client.policy.WritePolicy;

/**
 * Sets up the Aerospike database connection
 * Creates the event loops and the client used in the app
 */
@Configuration
public class AerospikeConfig {

    @Value("${aerospike.hosts}")
    private String host;

    @Value("${aerospike.port}")
    private int port;

    /**
     * Creates a pool of non-blocking I/O event loops, one per available CPU core
     *
     * @return the configured NioEventLoops instance
     */
    @Bean(destroyMethod = "close")
    NioEventLoops eventLoops() {
        EventPolicy eventPolicy = new EventPolicy();
        int loops = Runtime.getRuntime().availableProcessors();
        return new NioEventLoops(eventPolicy, loops);
    }

    /**
     * Builds and returns the Aerospike client using the configuration
     *
     * @param eventLoops the event loops to attach to the client
     * @return a configured AerospikeClient
     */
    @Bean(destroyMethod = "close")
    AerospikeClient aerospikeClient(NioEventLoops eventLoops) {
        ClientPolicy clientPolicy = new ClientPolicy();
        clientPolicy.eventLoops = eventLoops;

        WritePolicy defaultWritePolicy = new WritePolicy();
        defaultWritePolicy.sendKey = true;
        clientPolicy.writePolicyDefault = defaultWritePolicy;

        Host[] hosts = new Host[] { new Host(host, port) };
        return new AerospikeClient(clientPolicy, hosts);
    }
}