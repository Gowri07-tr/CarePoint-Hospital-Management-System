package com.hospital.backend.service;

import com.hospital.backend.entity.Appointment;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendRescheduledEmail(
            Appointment appointment,
            LocalDate oldDate,
            LocalTime oldStartTime,
            LocalTime oldEndTime) {

        String patientEmail = appointment.getPatient().getEmail();

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(patientEmail);
        message.setFrom("trgowri2007@gmail.com");
        message.setSubject("Your CarePoint Appointment Has Been Rescheduled");

        message.setText(
                "Dear " + appointment.getPatient().getName() + ",\n\n" +
                        "Your appointment at CarePoint has been updated.\n\n" +
                        "PREVIOUS APPOINTMENT:\n" +
                        "Date: " + oldDate + "\n" +
                        "Time: " + oldStartTime + " - " + oldEndTime + "\n\n" +
                        "UPDATED APPOINTMENT:\n" +
                        "Doctor: " + appointment.getDoctor().getName() + "\n" +
                        "Date: " + appointment.getAppointmentDate() + "\n" +
                        "Time: " + appointment.getStartTime() + " - " +
                        appointment.getEndTime() + "\n\n" +
                        "Please make a note of your updated appointment details.\n\n" +
                        "Thank you,\nCarePoint Hospital");
        System.out.println("Sending rescheduling email to: " + patientEmail);
        mailSender.send(message);
    }

    public void sendCancellationEmail(Appointment appointment) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(appointment.getPatient().getEmail());
        message.setFrom("trgowri2007@gmail.com");
        message.setSubject("Your CarePoint Appointment Has Been Cancelled");

        message.setText(
                "Dear " + appointment.getPatient().getName() + ",\n\n" +
                        "We would like to inform you that your appointment has been cancelled.\n\n" +
                        "Appointment Details:\n" +
                        "Doctor: " + appointment.getDoctor().getName() + "\n" +
                        "Date: " + appointment.getAppointmentDate() + "\n" +
                        "Time: " + appointment.getStartTime() + " - " +
                        appointment.getEndTime() + "\n\n" +
                        "If you would like to book another appointment, please visit CarePoint.\n\n" +
                        "Thank you,\nCarePoint Hospital");
        System.out.println("Sending cancellation email to: " + appointment.getPatient().getEmail());
        mailSender.send(message);
    }
}