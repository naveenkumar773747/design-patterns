# Kafka Interview Questions — Detailed Answers (100)

Comprehensive, in-depth answers to each question — suitable for interview preparation (Beginner → Advanced → Architect-level → Troubleshooting → Scenarios)


## 1. What is Kafka and why is it used?

Apache Kafka is a distributed event streaming platform used for building real-time data pipelines and streaming applications. Kafka stores streams of records in fault-tolerant durable logs and supports very high-throughput publish-subscribe messaging. Use-cases include event sourcing, log aggregation, metrics collection, change data capture (CDC), stream processing and decoupling microservices. Key strengths: high throughput, horizontal scalability, durability (disk-based storage), and a simple consumer model based on offsets.


## 2. Difference between Kafka and traditional message brokers (ActiveMQ, IBM MQ, RabbitMQ)?

Traditional brokers often focus on complex routing, message priority, and individual message acknowledgement semantics, frequently storing messages in per-message structures. Kafka differs by treating messages as immutable append-only logs persisted to disk, designed for sequential I/O and batching. Kafka emphasizes throughput and scalability (partitioning topics across brokers), consumer-controlled offsets for replayability, and retention-based storage rather than per-message deletion after consumption. Use Kafka when you need high throughput, replayability, and event streaming; use classic brokers for simple queuing and complex message-routing patterns.


## 3. What are Topics, Partitions and Offsets?

A Topic is a logical channel to which records are published. Topics are split into Partitions — ordered, immutable sequences of records that are the unit of parallelism. Each record within a partition has an Offset — a monotonically increasing ID representing its position. Consumers track offsets to know which messages they've processed. Partitions enable parallel consumers and distribute load; ordering is guaranteed only within a partition.


## 4. What are Producers, Consumers, Brokers, Zookeeper/KRaft?

Producer: client that publishes records to topics. Consumer: client that subscribes to topics and reads records. Broker: Kafka server that stores data and serves clients. Historically, ZooKeeper managed cluster metadata and leader election. KRaft (Kafka Raft) is Kafka's built-in metadata quorum that removes ZooKeeper, simplifying operations and improving metadata scalability. KRaft uses a Raft-like consensus protocol for controller quorum and metadata management.


## 5. What is a Consumer Group? Why do we need it?

A Consumer Group is a named group of consumer instances that coordinate to consume records from a set of partitions in a topic. Each partition is consumed by exactly one consumer instance in a group, enabling parallelism and scaling of consumption. Consumer groups enable load balancing and fault tolerance: if one consumer fails, its partitions are rebalanced among remaining members.


## 6. What is replication factor? How does Kafka achieve high availability?

Replication factor is the number of broker replicas that store a copy of each partition. Kafka replicates partition data across brokers to provide fault tolerance. Each partition has one leader (handles reads/writes) and multiple followers. Followers replicate the leader's log. If the leader fails, an in-sync follower is elected leader, ensuring availability. In-Sync Replica (ISR) concept ensures only replicas that are up-to-date are eligible to become leaders.


## 7. What is acks=0, 1, all? Which one is safest?

ack=0: Producer does not wait for any acknowledgement — lowest latency but highest risk of data loss. ack=1: Leader broker acknowledges immediately after writing the record to its local log — moderate durability; if leader crashes before followers replicate, data can be lost. ack=all (or -1): Waits for all in-sync replicas to acknowledge — highest durability and safety (assuming replication factor > 1). This is typically the safest choice when combined with min.insync.replicas.


## 8. How does a producer determine which partition to publish to?

Partition selection order: 1) If a partition is explicitly provided by the producer API, it is used. 2) If a message key is provided, Kafka uses a partitioner (default: hash(key) % num_partitions) to route messages with the same key to the same partition (preserving order). 3) If no key, a round-robin or sticky partitioner distributes records evenly across partitions for load balancing.


## 9. What is idempotent producer? Why do we need it?

Idempotent producer ensures retrying sending the same record won't result in duplicates. It does this by assigning sequence numbers per partition and producer ID (PID). Broker rejects duplicates based on these sequence numbers. Useful in unreliable networks or transient errors where producers must retry; combined with acks=all and retries, idempotence helps provide at-least-once semantics without duplication—or when combined with transactions, it helps exactly-once semantics.


## 10. What is max.in.flight.requests.per.connection?

This setting controls how many unacknowledged requests the producer can send to a broker connection concurrently. Higher values increase throughput but raise the chance of out-of-order writes when retries occur. For strict ordering with retries, set it to 1; for higher throughput, use higher values carefully with idempotence enabled.


## 11. How do you guarantee ordering in Kafka?

Ordering is guaranteed only within a single partition. To preserve order you must ensure all related messages use the same key so they land in the same partition. Across partitions, no global ordering guarantee exists. For strong end-to-end ordering across consumers, processing must be single-threaded per partition or use mechanisms to coordinate across partitions (which reduces parallelism).


## 12. Difference between sync and async send?

sync send: producer blocks until the send future completes (ack received or error) — simpler semantics, higher latency. async send: producer sends and receives a Future/Callback, not blocking the calling thread — higher throughput, lower latency, but requires handling callback errors and retries.


## 13. How does a consumer know where to read from?

Consumers read using offsets. On start, a consumer can be configured to read from earliest, latest, or a specific offset if stored. Consumer groups rely on Kafka’s group coordinator to track committed offsets (in Kafka’s __consumer_offsets topic) so consumers resume from last committed positions. Developers can also manage offsets externally (e.g., in a database).


## 14. What is consumer rebalancing?

Rebalancing is the process where partitions are reassigned among consumers in a group when membership changes (join/leave/failure) or partition set changes. During rebalance, consumers stop processing assigned partitions, group coordinator performs assignment, and consumers fetch new partitions and offsets. Frequent rebalances can cause processing pauses and must be minimized.


## 15. What is heartbeat interval, session timeout, max.poll.interval.ms?

heartbeat.interval.ms: how frequently consumer sends heartbeats to the group coordinator to show liveness. session.timeout.ms: max time coordinator waits without heartbeats before considering consumer dead and triggering rebalance. max.poll.interval.ms: max time between calls to poll(); if a consumer does not call poll() within this interval, it is considered failed and triggers rebalance. Proper tuning depends on processing time and throughput.


## 16. What is offset commit? Auto vs manual commit?

Offset commit stores the consumer’s progress (position) so it can resume from that point. Auto-commit (enable.auto.commit=true) periodically commits offsets automatically — easier but riskier if processing hasn't completed when commit occurs. Manual commit gives precise control: commit after processing each record or batch to avoid losing or duplicating work (commitSync vs commitAsync trade-offs).


## 17. What happens if a consumer crashes before committing offset?

If a consumer crashes before committing processed offsets, on restart another consumer (or the same consumer) will read from the last committed offset, reprocessing messages that were processed but not committed — leading to possible duplicates. To avoid duplicate side effects, design processing to be idempotent or use transactions when necessary.


## 18. How to handle “poison messages”?

Poison messages are malformed or cause processing to repeatedly fail. Strategies: 1) Send to a Dead Letter Queue (DLQ) after a retry threshold. 2) Log and alert for manual inspection. 3) Use schema validation at producer side and Schema Registry to prevent bad data. 4) Build idempotent/transactional consumers and add circuit-breaker/retry policies.


## 19. Explain Kafka storage internals (Segments, Indexes, Log files).

Kafka stores partition data in segment files on disk — each segment contains a contiguous range of messages and has an associated index mapping offsets to file positions. As logs grow, older segments are eligible for deletion or compaction according to retention policies. Index files speed up offset lookups; segments allow efficient sequential disk I/O and easy truncation or deletion.


## 20. What is log compaction? How does it work internally?

Log compaction keeps only the latest value for each message key within a topic (guaranteeing at-least-one record for each key) — useful for changelog topics or maintaining current state. Internally, compaction identifies keys and writes a compacted segment that retains the newest offset per key, deleting older keys. It runs in the background and is not immediate; compaction and retention policies can be tuned.


## 21. What is KRaft? How is it different from Zookeeper?

KRaft (Kafka Raft) is Kafka’s built-in metadata quorum that eliminates ZooKeeper. KRaft uses an internal Raft-based quorum for controller metadata and leader election, simplifying cluster deployment and providing tighter integration, better metadata scalability, and fewer moving parts. ZooKeeper was an external dependency managing metadata; KRaft migrates that responsibility into Kafka itself.


## 22. What is ISR (In-Sync Replicas)?

ISR is the set of replicas that are caught up with the leader’s log within a configured threshold. Only replicas in ISR are eligible to be elected leader. If a follower falls too far behind, it is removed from ISR until it catches up. ISR ensures data durability guarantees because writes are acknowledged by replicas within ISR.


## 23. What is leader & follower partition?

Leader replica handles all read and write requests for a partition. Followers replicate the leader's log. Under normal operation clients only interact with the leader. If the leader fails, an ISR follower is elected leader to continue serving requests.


## 24. What causes a leader election?

Leader election happens when the current leader fails (broker crash, network partition), when a broker restarts, or when administrative actions move partition leadership. Zookeeper/KRaft coordinates election; only in-sync replicas are considered to avoid data loss.


## 25. What is rack-awareness?

Rack-awareness allows Kafka to place replicas on brokers across different racks or availability zones to improve fault tolerance. By configuring broker.rack and the replica-placement strategy, Kafka ensures that replicas are distributed across failure domains to avoid data loss when a rack or AZ fails.


## 26. How does Kafka guarantee exactly-once? (EOS v2)

Kafka achieves exactly-once semantics primarily via idempotent producers, transactional producers/consumers, and atomic commit of producer writes and consumer offsets. EOS v2 improved protocol handles sequence numbers and producer IDs, and transaction coordinators ensure that a set of writes and offset commits either all succeed or are aborted. This eliminates duplicates and partial writes across topics/partitions when used correctly.


## 27. What is transactional producer?

A transactional producer can group multiple send operations into an atomic transaction that either commits or aborts as a unit. It lets applications achieve end-to-end exactly-once semantics when consuming, processing, and producing to topics: consume → process → produce → commit offsets in a single transaction.


## 28. How to tune throughput for producer?

Key knobs: enable batching (linger.ms), batch.size, compression.type, acks (trade-off durability vs latency), buffer.memory, and using async sends with efficient serializers. Use larger batches to amortize network cost, compression to reduce bytes over the wire, and tune linger.ms to accumulate more records. Monitor latency and broker CPU/disk/network to avoid bottlenecks.


## 29. How to tune consumer performance?

Tune fetch.min.bytes and fetch.max.wait.ms to increase batch sizes; increase max.poll.records for larger processing batches; optimize deserializers; scale consumers across partitions; implement multi-threaded processing carefully (one thread per partition or use worker pools with ordered commit strategies). Also monitor GC, network and commit frequency to tune throughput vs latency.


## 30. What is compression in Kafka? Which one is best (gzip/snappy/lz4/zstd)?

Kafka supports gzip, snappy, lz4, zstd. Compression reduces network and storage I/O. gzip offers best compression ratio but higher CPU cost and latency; snappy and lz4 are fast with moderate compression — good for low-latency high-throughput scenarios. zstd provides a middle ground: better compression than lz4/snappy with reasonable CPU costs and is often a strong default for modern deployments. Choice depends on throughput, CPU availability, and latency requirements.


## 31. How Kafka ensures durability if it is disk-based?

Kafka writes records to disk sequentially which is efficient and durable; combined with replication across brokers and configurable acks and min.insync.replicas, it ensures durability. OS page cache improves performance but flush-to-disk policies (e.g., log.flush.settings) and broker configurations can force fsyncs. Durable guarantees depend on replication and acknowledgement configurations.


## 32. Why do we need Schema Registry?

Schema Registry provides centrally managed schemas (Avro/Protobuf/JSON Schema) and compatibility checks enabling producers and consumers to evolve schemas safely. It prevents incompatible schema changes, allows binary compact serialization (Avro/Protobuf), and decouples schema evolution from code changes via versioning and compatibility modes (backward/forward/full).


## 33. Explain backward, forward, full compatibility.

Backward compatible: new schema can read data written with previous schema versions (consumers with new schema can read old data). Forward compatible: old consumers can read data written with new schema. Full compatibility: both backward and forward compatible — new and old can read each other's data. Choose compatibility mode based on consumer/producer deployment patterns.


## 34. How does “breaking changes” impact producers & consumers?

Breaking changes (like removing required fields or changing types incompatibly) can cause consumers to fail to deserialize or misinterpret data. Mitigation: use Schema Registry with compatibility checks, introduce additive changes (optional fields), deploy consumers and producers in coordinated rollouts, and version topics if necessary. Implement backward/forward-safe schema changes.


## 35. Difference between JSON and Avro / Protobuf?

JSON: human-readable, flexible schema-less but larger on wire and slower to parse. Avro/Protobuf: binary compact formats with schema support (fast serialization, smaller payloads). Avro embeds schema IDs via Schema Registry for evolution; Protobuf requires a .proto schema and supports strong typing. For high-throughput systems, Avro/Protobuf are preferred.


## 36. What is Kafka Streams? How it differs from Spark/Flink?

Kafka Streams is a lightweight Java library for building stream-processing apps directly on top of Kafka. It provides DSLs for transformations, joins, windowing, and stateful processing and runs within application processes (no separate cluster). Spark/Flink are separate distributed processing engines with more powerful batch/stream features, heavy resource managers, and richer APIs for complex analytics. Streams excels for easy deployment, tight Kafka integration, and microservice-style stream processors.


## 37. What is state store and changelog topic?

State store: local persistent storage used by Kafka Streams to keep application state (e.g., aggregations). Changelog topic: special internal topic where state updates are replicated to Kafka so state can be rebuilt or restored on failure. Changelog ensures fault-tolerance: when a Streams instance restarts, it can restore state from the changelog.


## 38. What is windowing?

Windowing groups events into finite time-bound buckets for aggregations or joins when dealing with unbounded streams. Types include tumbling windows (non-overlapping), hopping windows (fixed-size with overlap), sliding windows (event-time based), and session windows (inactivity-based). Windowing semantics must handle out-of-order events—use event time and watermarks where supported.


## 39. How does Kafka Streams handle exactly-once?

Kafka Streams leverages Kafka’s transactional APIs and EOS features to atomically commit outgoing messages and offsets, ensuring that processing results are committed exactly once. It uses the Streams producer and a transactions-enabled write path for sinks and changelog commits. Proper configuration (processing.guarantee=exactly_once_v2) and backing Kafka versions are required.


## 40. Difference between KStream and KTable?

KStream represents an unbounded, elastic sequence of records (stream of events). KTable represents a changelog stream interpreted as a table of key→latest-value (point-in-time view). Operations differ: joins against KTables are table-based (latest-value), while KStream joins are event-based. KTable is used for lookups and stateful operations with the latest state per key.


## 41. How does Kafka provide Authentication? (SASL/SSL)

Kafka supports TLS (SSL) for mutual TLS authentication and encryption-in-transit, and SASL mechanisms (PLAIN, SCRAM, GSSAPI/Kerberos, OAUTHBEARER) for authentication. Clients and brokers can be configured to require TLS for secure channels and to require specific SASL mechanisms to authenticate identities.


## 42. How does Kafka provide Authorization? (ACLs)

Kafka uses ACLs (Access Control Lists) to authorize client operations (produce, consume, create topics, describe, etc.) configured per principal. ACLs can be managed via kafka-acls.sh and stored in Zookeeper or in Kafka’s metadata (KRaft). Role-based access can be layered on top via proxies or enterprise tooling.


## 43. How do you secure Kafka REST proxy?

Secure Kafka REST Proxy by enabling TLS, requiring client authentication, using OAuth or token-based authentication for clients, applying RBAC or API gateway policies, enabling authorization rules at the proxy level, and limiting CORS. Monitor and rate-limit to avoid abuse.


## 44. How does encryption at-rest & in-transit work?

In-transit: enable TLS/SSL on broker listeners and client configs so network traffic is encrypted. At-rest: enable OS/disk-level encryption or cloud-provider encryption for broker storage; additionally, use Kafka features like encryption in storage layers where supported (some offerings provide native encryption at rest). Ensure key management and rotation policies are in place.


## 45. How to increase partitions of an existing topic?

Use kafka-topics.sh --alter --partitions <new_count> --topic <topic>. Partition increase is allowed but decreasing partitions is not. Increasing partitions changes partition assignment and key placement; ordering guarantees across the topic may be affected. After increasing partitions, consider rebalancing producers/consumers and repartitioning data if strict key→partition mappings are required.


## 46. What happens internally when partitions increase?

Kafka creates new partition directories and updates metadata. Existing data remains in original partitions — existing keys continue to map to old partitions (hash(key) modulo old_partition_count) until producers re-evaluate modulo new partition count which may change key→partition mapping. Repartitioning existing data won't be automatic; applications requiring uniform distribution for historical data must migrate data manually.


## 47. How to rebalance cluster manually?

Rebalancing leadership can be done using utilities: kafka-preferred-replica-election.sh (deprecated in KRaft), or via kafka-reassign-partitions.sh to move partitions between brokers. Confluent control tools and Cruise Control can automate optimal rebalancing. Always plan reassignments to minimize impact and monitor ISR, CPU, and network during the operation.


## 48. How to check consumer lag? Tools?

Consumer lag = latest_partition_offset - committed_offset. Tools: kafka-consumer-groups.sh (built-in), Burrow (LinkedIn), Confluent Control Center, Cruise Control, Grafana + Prometheus metrics (exported by consumer apps or Kafka brokers). Monitoring lag helps detect slow consumers or bottlenecks.


## 49. How to handle broker downtime?

With proper replication and ISR, broker downtime should be transparent: followers take over leadership. Ensure replication factor >1 and min.insync.replicas configured. For planned maintenance, prefer controlled partition reassignments and graceful broker shutdowns. For unexpected downtime, monitor leader election, check under-replicated partitions, and restore brokers, ensuring they rejoin ISR and catch up.


## 50. How to expand a Kafka cluster?

Add new brokers and update broker.config with correct broker.id and metadata settings. Use partition reassignment to redistribute partitions across new brokers (kafka-reassign-partitions.sh or Cruise Control). Rebalance replicas and leadership to use new capacity, and monitor cluster metrics. For KRaft clusters, follow KRaft-specific controller quorum expansion procedures.


## 51. Consumer is reading very slow — root causes?

Possible causes: high deserialization/processing time, consumer stuck on long GC pauses, small fetch sizes (fetch.min.bytes), high max.poll.interval.ms misconfiguration, slow disk or network on broker, skewed partition distribution (one consumer doing most work), or backpressure from downstream systems. Profile the consumer application, monitor consumer metrics, and tune fetch/max.poll settings or scale consumer instances.


## 52. Consumer lag is continuously increasing — how to fix?

Identify bottleneck: increase consumer parallelism by adding more consumer instances (subject to partition limits), optimize processing (faster deserializers, I/O batching), increase fetch sizes, or scale brokers to handle throughput. If partition count is low relative to throughput, consider increasing partitions (with careful migration). Also check for network/broker resource constraints.


## 53. Duplicate messages — why does it happen?

Duplicates occur due to retries (producer retries), idempotence not enabled, or consumer reprocessing when offsets weren’t committed after processing. Network partitions, partial failures, or incorrect transactional configuration can also cause duplicates. Fix by enabling idempotence/transactions or making consumers idempotent and committing offsets after processing.


## 54. Messages printed out of order — why?

Ordering is only guaranteed per partition; if a topic has multiple partitions and messages with different keys are placed in different partitions, consumers reading from multiple partitions may process messages in an interleaved order. Also, multi-threaded processing within a consumer without partition affinity can reorder messages. To maintain order, use a single partition for that key or ensure single-threaded processing per partition.


## 55. Producer timeouts — what to check?

Check broker availability, network connectivity, acks configuration, linger.ms and batch settings, and producer buffer.memory exhaustion. Also inspect broker logs for request timeouts or leader unavailability. Increase request.timeout.ms or retries if transient issues are expected; fix underlying broker/network issues for persistent problems.


## 56. High disk usage — root causes?

Large retention settings, lack of log compaction or cleanup, retention.bytes/retention.ms misconfiguration, large message sizes, or topic misuse (e.g., storing huge binary blobs). Check broker log directories, segment sizes, and retention policies. Consider enabling tiered storage (if supported) or increase disk capacity and clean up unused topics.


## 57. Topic not receiving messages — how do you debug?

Check producer logs for errors, ensure topic exists and producer is configured with correct bootstrap servers and security settings. Verify broker health and leader existence for partitions (kafka-topics.sh --describe). Check ACLs, quotas, and network/firewall issues. Use tools to produce test messages and confirm they appear in topic.


## 58. Partition stuck in offline state — possible reasons?

Leader broker crashed and no ISR follower is eligible or network isolation prevents followers catching up; metadata issues; misconfigured replicas; or disk corruption on replicas. Inspect broker logs, check under-replicated partitions and ISR, and ensure followers are reachable and healthy. Reassign partitions if needed.


## 59. CPU usage high on Brokers — what to check?

High CPU can be caused by heavy compression (gzip/zstd CPU cost), large number of requests, controller tasks, many small requests, or background compaction and GC. Monitor request rates, JVM GC behavior, I/O wait, and compression workload. Scale brokers or tune compression and thread pools.


## 60. Kafka rebalance happening frequently — why?

Causes: short session.timeouts or heartbeat intervals leading to false consumer death, consumer instances frequently joining/leaving (unstable network), long processing times exceeding max.poll.interval.ms, or buggy consumer logic. Tune timeouts, ensure stable connections, and optimize consumer processing to reduce rebalances.


## 61. How did you design Kafka architecture in your project?

Answer focusing on context: describe topics, partition strategy, replication factor, schema strategy, retention, producers/consumers patterns, stateful stream processing, monitoring, and operational plans. Include reasons for choices (throughput, durability, cost), failover strategies, and any optimization (compression, batching, idempotence). Describe CI/CD, testing, and disaster recovery plans.


## 62. Why did you choose Kafka over RabbitMQ?

Explain trade-offs: Kafka chosen for high-throughput event streaming, retention and replayability, horizontal scalability, and better support for stream-processing and analytics. RabbitMQ is better for complex routing, per-message acknowledgements, or when low-volume transactional queueing is needed. Back up the decision with metrics and product requirements.


## 63. How do you maintain backward compatibility in production?

Use Schema Registry with compatibility rules, avoid breaking changes (remove optional fields only after deprecation), use versioned topics if needed, coordinate consumer/producer deployments, and implement graceful fallback logic. Provide consumer-side resilience with tolerant deserialization and feature-flagged changes.


## 64. How do you handle schema evolution?

Use Schema Registry, semantic versioning, and compatibility checks (backward/forward/full). Design schemas with optional/additive fields, avoid removing fields or changing types incompatibly, and test schema upgrades in staging. When necessary, create a migration plan for consumers to adopt new schemas.


## 65. How do you ensure no data loss in your Kafka system?

Use replication factor >1, acks=all with appropriate min.insync.replicas, monitor under-replicated partitions, enable disk and network redundancy, and test failure scenarios. Use durable storage for brokers and ensure offset commit reliability (transactions for exactly-once where needed). Implement monitoring/alerting for replication and broker health.


## 66. How did you monitor Kafka?

Prometheus + JMX exporter or Confluent metrics forwarding into Grafana dashboards for broker, producer and consumer metrics. Monitor consumer lag, ISR, under-replicated partitions, broker CPU/disk/network, request rates, and GC. Use alerting for lag thresholds, broker down, or increased latency. Use tools like Burrow for consumer-lag alerting.


## 67. How do you test Kafka code in local?

Use Embedded Kafka (e.g., EmbeddedKafka for JVM tests), Testcontainers to spin up Kafka/ZooKeeper or KRaft in docker for integration tests, and unit-test serialization/deserialization logic with schema registry mock or in-memory registry. For stream processing, use TopologyTestDriver for Kafka Streams.


## 68. What is your retry mechanism for failures?

Design retries with exponential backoff and jitter, combine with dead-letter topics after a retry threshold, make processing idempotent, and use transactional producers where applicable. For producer transient errors allow retries with idempotence enabled; for consumer processing errors, isolate retries in consumer code and route persistent failures to DLQ.


## 69. How do you handle dead letter topics?

Create a DLQ topic schema with metadata (headers) describing failure reason, limit retention appropriately, and build separate consumers/processes to inspect and reprocess messages. Ensure alerts on DLQ rates and automated policies for triage. Avoid using DLQs as a long-term store—process, fix, and re-ingest if appropriate.


## 70. What is your partition strategy in real time?

Partition by a stable key representing the shard (e.g., userId, accountId) to ensure ordering per key; choose partition count based on expected throughput and consumer parallelism. Consider even key distribution, hot-key mitigation (hashing with salt or fan-out patterns), and plan capacity for future scaling (e.g., avoid very small partition counts).


## 71. What problems does Kafka solve in microservices?

Kafka decouples services by asynchronous event-driven communication, handles buffer/backpressure between services, enables event sourcing and audit logs, supports stream processing and real-time analytics, and provides durable storage with replayability. It helps build resilient systems with scalability and loose coupling.


## 72. How does Kafka ensure horizontal scalability?

Kafka partitions topics and distributes partitions across brokers. Consumers can scale by adding instances in a group up to the number of partitions. Brokers can be added to increase capacity and partition reassignment redistributes load. This partition-driven model enables horizontal scaling for both producers and consumers.


## 73. What is event-driven architecture vs request-response?

Event-driven: components communicate via events asynchronously; producers emit events and consumers react—good for decoupling and eventual consistency. Request-response: synchronous call-and-response pattern with direct coupling and immediate results. Event-driven supports better resiliency and scalability but increases complexity for consistency and ordering.


## 74. What is backpressure? How does Kafka handle it?

Backpressure is the system’s ability to slow down producers or consumers when downstream cannot keep up. Kafka provides buffering with retention, producer throttling via quotas, and consumer lag metrics. Clients should implement flow control (e.g., producer backpressure when buffer.memory is full) and consumers should process efficiently or scale out.


## 75. What is at-most-once / at-least-once / exactly-once delivery?

At-most-once: messages may be dropped but never duplicated — producer does not retry and consumer commits before processing. At-least-once: messages are retried until acknowledged; duplicates possible (common default). Exactly-once: each message is processed once and only once — achieved using Kafka transactions and idempotent producers combined with atomic offset commits.


## 76. What is Kafka Connect?

Kafka Connect is a framework to move large collections of data into and out of Kafka using connectors (source and sink) with scalable distributed and standalone modes. Connect simplifies integration with databases, storage systems, and other services without custom code. It supports transformations (SMTs), offsets management, and connector configuration.


## 77. What is Confluent Control Center?

Confluent Control Center is a management and monitoring UI for Confluent Platform offering visibility into topics, consumer lag, broker health, schema registry, connectors, and more. It provides operational metrics, alerts, and management workflows for enterprise Kafka clusters.


## 78. What is Confluent REST Proxy?

REST Proxy exposes HTTP endpoints to produce and consume Kafka messages without native Kafka clients. Useful for environments where language support is limited or for lightweight integrations. Secure it with TLS and auth for production use.


## 79. What is Schema Registry compatibility?

Schema Registry enforces compatibility rules on schema evolution (backward/forward/full) ensuring producers cannot register incompatible schemas. It stores schema versions and provides an ID for compact serialization of data in Kafka messages.


## 80. What is Tiered Storage?

Tiered Storage offloads older segment data to cheaper long-term storage (cloud/object store) while keeping recent segments on local broker disks. It reduces on-disk storage requirements and costs while maintaining logical topic retention. Implementations vary (Confluent/Apache features).


## 81. What is Confluent Cluster Linking?

Cluster Linking allows replicating topics across distinct Kafka clusters (often across data centers or cloud regions) for disaster recovery, data locality, or migration. It is an admin-managed replication mechanism separate from MirrorMaker with features to manage latency and bandwidth.


## 82. Kafka without Zookeeper (KRaft mode).

KRaft (Kafka Raft) mode removes ZooKeeper by embedding metadata quorum within Kafka. Benefits: simplified architecture, improved metadata scalability, and easier operations. Requires migration from ZooKeeper-based clusters to KRaft in production when supported versions are used.


## 83. Exactly-Once Semantics v2.6+

EOS v2 offers protocol and performance improvements to transactional guarantees with reduced coordinator overhead and better scaling. It simplifies producer client internals and improves correctness across restarts. Use the processing.guarantee setting and up-to-date clients/servers to leverage EOS improvements.


## 84. Unified Kafka Raft Metadata mode

Unified KRaft metadata mode centralizes metadata handling in Kafka using Raft-based controllers. It unifies metadata and streamlines management, removing ZooKeeper’s external dependency. It improves controller scalability and metadata operations.


## 85. Tiered Storage

See Q80. Modern Kafka supports moving older segments to remote storage and fetching them on demand. This reduces local storage requirements for long retention topics and supports compliance or cost-optimized retention strategies.


## 86. Remote Log Store

Remote Log Store is the component enabling tiered storage — a remote object store where older segments are archived and retrieved when consumers need older offsets. It requires orchestration for fetch latency and metadata mapping.


## 87. Kafka 3.x major improvements

3.x series introduced stability, KRaft improvements, ZSTD compression support, improved metrics, enhanced security and configuration changes, and operational improvements. Check release notes for version-specific features for the exact set applicable to your cluster version.


## 88. Rack-aware partition placement improvements

Recent improvements ensure better replica distribution across racks/AZs for fault tolerance. By configuring broker.rack and using placement strategies, Kafka tries to avoid correlated failures affecting all replicas of a partition.


## 89. JBOD support

JBOD (Just a Bunch Of Disks) support allows brokers to use multiple disks independently for log directories, improving I/O parallelism and storage utilization. Kafka can balance partitions across disks and handle disk-level failures more gracefully.


## 90. Metadata scaling improvements

Efforts around KRaft and metadata partitioning aim to scale metadata handling for clusters with many topics/partitions. Improvements reduce controller bottlenecks and speed up metadata updates and cluster operations.


## 91. You get duplicate events in production — find the root cause.

Investigate producer retries and idempotence settings, transactional configuration, consumer offset commit timing, and network errors. Check broker logs for duplicate append confirmations and look for reprocessing in consumers after crashes. Enable idempotence or transactions and make consumers idempotent to prevent duplicates.


## 92. A consumer is stuck on a particular partition — how do you debug?

Check consumer logs for deserialization errors or exceptions during processing that might prevent poll() from progressing. Verify consumer thread liveness, check offset and partition assignment, and inspect broker partition leadership and replica health. If the message causes repeated failure, move it to DLQ after retries.


## 93. A topic receiving 1 million messages/sec — how to design cluster?

Design with high partition counts distributed across many brokers, ensure network (10/25/40/100Gb depending on scale), fast disks (NVMe/SSD), tune JVM and GC, use efficient serializers/compression, and provision separate clusters for ingestion and processing if needed. Use tiered storage for retention and partitioning strategies for consumers. Use monitoring and autoscaling plans.


## 94. A single partition is severely lagging — what do you check?

Check if the consumer assigned to that partition is slow or crashed; check hot-key causing disproportionate load; inspect consumer processing for blocking calls or heavy I/O; verify broker performance for that partition host (disk, CPU). Consider rebalancing or splitting load (fan-out pattern) if required.


## 95. Broker crashed before flushing messages — is data lost?

If the broker crashed after acknowledging writes (and acks were received by producer), data might still be on followers if replication is configured; otherwise data can be lost if leader crashed before replication and acks were not durable (ack settings). With acks=all and sufficient ISR, risk of loss is minimal. Recover by ensuring followers replicate and by checking unclean.leader.election settings (avoid enabling unclean leaders).


## 96. How to design transactions across microservices using Kafka?

Use Kafka transactions for atomic writes spanning multiple topics/partitions within a single producer transaction. For multi-service transactions, use event-driven sagas or outbox pattern: write events to an outbox table in the same DB transaction as the service’s state change, and use a connector to publish events to Kafka, enabling eventual consistency and easier rollback strategies.


## 97. You need to migrate Kafka cluster — how do you do it with zero downtime?

Use MirrorMaker 2 / Cluster Linking to replicate topics to new cluster, keep consumers/producers switched gradually, move traffic via DNS/load balancer or bootstrap server config updates, ensure offsets and consumer groups are mirrored or handle consumer offset translation, validate data parity, and cutover during low-traffic windows. Test thoroughly in staging.


## 98. A topic needs to be replayed — how do you reprocess messages?

If retention still holds data, reconfigure consumers to read from an earlier offset (earliest or a specific offset) or create a new consumer group to reprocess. For processed data stored externally, use changelog topics or rebuild state from the topic. Ensure idempotent processing or use new topics with different consumer group IDs to avoid interfering with production consumers.


## 99. Kafka Streams suddenly restarts — why?

Causes: uncaught exceptions in stream processing, state store restoration failures, OOM/GC issues, transactional timeouts, or external dependency issues. Check application logs for exceptions, monitor memory and restore operations, and ensure changelog topic availability for state restore.


## 100. How to guarantee ordering + exactly once + high throughput together?

Use partitioning by key to preserve order within partitions, enable idempotent producers and transactions to achieve exactly-once semantics, and tune batch sizes, linger.ms, compression, and partition counts to maintain throughput. Remember ordering and throughput are trading spaces: keeping strict ordering often reduces parallelism, so balance partitioning strategy with throughput requirements.

