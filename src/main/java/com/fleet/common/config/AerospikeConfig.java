package com.fleet.common.config;

import com.aerospike.client.AerospikeClient;
import com.aerospike.client.Host;
import com.aerospike.client.async.EventPolicy;
import com.aerospike.client.async.NioEventLoops;
import com.aerospike.client.policy.ClientPolicy;
import com.aerospike.client.policy.WritePolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AerospikeConfig {

    @Value("${spring.aerospike.hosts}")
    private String host;

    @Value("${spring.aerospike.port}")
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