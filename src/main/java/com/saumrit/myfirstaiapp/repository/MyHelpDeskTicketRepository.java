package com.saumrit.myfirstaiapp.repository;

import com.saumrit.myfirstaiapp.model.HelpDeskTicket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MyHelpDeskTicketRepository extends JpaRepository<HelpDeskTicket,Long> {
}
