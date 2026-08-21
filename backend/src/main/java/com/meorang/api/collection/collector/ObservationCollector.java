package com.meorang.api.collection.collector;

import java.util.List;

@FunctionalInterface
public interface ObservationCollector {

    List<CollectedObservation> collect(CollectionRequest request);
}
