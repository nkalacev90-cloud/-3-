package ru.ithub.helpdesk.repository;

import ru.ithub.helpdesk.model.Ticket;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {
    long nextId();
    Ticket save(Ticket ticket);
    Optional<Ticket> findById(long id);
    List<Ticket> findAll();
}
