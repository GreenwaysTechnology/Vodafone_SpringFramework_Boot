package com.telvora.recharge.repository;

import com.telvora.recharge.model.Subscriber;

import java.util.List;
import java.util.Optional;

/** Storage abstraction for subscribers. Today in memory, later a database. */
public interface SubscriberRepository {

    Optional<Subscriber> findByMsisdn(String msisdn);

    void save(Subscriber subscriber);

    List<Subscriber> findAll();
}
