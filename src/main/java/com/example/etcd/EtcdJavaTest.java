package com.example.etcd;

import io.etcd.jetcd.ByteSequence;
import io.etcd.jetcd.Client;
import io.etcd.jetcd.KV;
import io.etcd.jetcd.kv.GetResponse;
import io.etcd.jetcd.kv.PutResponse;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class EtcdJavaTest {
    public static void main(String[] args) throws Exception {
        Client client = Client.builder()
                .endpoints("http://127.0.0.1:2379")
                .connectTimeout(Duration.ofSeconds(3))
                .retryMaxAttempts(1)      // fail faster while debugging
                .waitForReady(false)      // do not wait forever for server readiness
                .build();

        KV kvClient = client.getKVClient();

        ByteSequence key = ByteSequence.from("foo/11", StandardCharsets.UTF_8);
        ByteSequence value = ByteSequence.from("bar/111", StandardCharsets.UTF_8);

        // ✅ Put key and wait for completion
        PutResponse putFuture = kvClient.put(key, value).get(5, TimeUnit.SECONDS);
        System.out.println("Key put successfully!" + putFuture);

        // ✅ Get key and wait for response
        CompletableFuture<GetResponse> getFuture = kvClient.get(key);
        GetResponse response = getFuture.get();
        response.getKvs().forEach(kv ->
                System.out.println(kv.getKey().toString(StandardCharsets.UTF_8) + " -> " +
                        kv.getValue().toString(StandardCharsets.UTF_8))
        );

        kvClient.close();
        client.close();
    }
}