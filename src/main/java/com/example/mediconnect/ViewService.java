package com.example.mediconnect;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ViewService {
    private final UserRepository users;

    public ViewService(UserRepository users) {
        this.users = users;
    }

    public List<Views.AppointmentRow> rows(List<Appointment> list) {
        Set<Long> ids = list.stream().map(Appointment::getPatientId).collect(Collectors.toSet());
        Map<Long, String> names = new HashMap<>();
        users.findAllById(ids).forEach(u -> names.put(u.getId(), u.getFullName()));
        return list.stream()
                .map(a -> new Views.AppointmentRow(a, names.getOrDefault(a.getPatientId(), "Unknown")))
                .toList();
    }
}
