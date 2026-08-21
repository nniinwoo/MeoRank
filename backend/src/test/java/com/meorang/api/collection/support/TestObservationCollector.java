package com.meorang.api.collection.support;

import com.meorang.api.collection.collector.CollectedObservation;
import com.meorang.api.collection.collector.CollectionRequest;
import com.meorang.api.collection.collector.ObservationCollector;
import java.util.List;

public class TestObservationCollector implements ObservationCollector {

    private final List<CollectedObservation> observations;
    private int invocationCount;

    public TestObservationCollector(List<CollectedObservation> observations) {
        this.observations = observations;
    }

    @Override
    public List<CollectedObservation> collect(CollectionRequest request) {
        invocationCount++;
        return observations;
    }

    public int getInvocationCount() {
        return invocationCount;
    }
}
