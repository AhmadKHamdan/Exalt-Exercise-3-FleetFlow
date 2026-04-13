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

@Configuration
public class AerospikeConfig {

    @Value("${aerospike.hosts}")
    private String host;

    @Value("${aerospike.port}")
    private int port;

    @Bean(destroyMethod = "close")
    public NioEventLoops eventLoops() {
        EventPolicy eventPolicy = new EventPolicy();
        int loops = Runtime.getRuntime().availableProcessors();
        return new NioEventLoops(eventPolicy, loops);
    }

    @Bean(destroyMethod = "close")
    public AerospikeClient aerospikeClient(NioEventLoops eventLoops) {
        ClientPolicy clientPolicy = new ClientPolicy();
        clientPolicy.eventLoops = eventLoops;

        WritePolicy defaultWritePolicy = new WritePolicy();
        defaultWritePolicy.sendKey = true;
        clientPolicy.writePolicyDefault = defaultWritePolicy;

        Host[] hosts = new Host[] { new Host(host, port) };
        return new AerospikeClient(clientPolicy, hosts);
    }
}