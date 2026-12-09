package lru;

import dll.node.Node;

record ExpiryRecord<K, V>(
    Node<K, V> node,
    long expiresAtNanos,
    long version
) {}
