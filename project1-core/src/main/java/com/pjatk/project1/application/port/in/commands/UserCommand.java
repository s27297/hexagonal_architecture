package com.pjatk.project1.application.port.in.commands;

import com.pjatk.project1.domain.User;

public interface UserCommand {
     String save(User user);
     User update(String id,User user);
     boolean delete(String id);
     String addSprawnosc(String id,User.Sprawnosc sprawnosc);
     String deleteSprawnosc(String id,int source_id);
     String addPayment(String id,User.Payment payment);
     String deletePayment(String id,int source_id);
     String updatePayment(String id, User.Payment payment);
     String updateSprawnosc(String id, User.Sprawnosc sprawnosc);
}
