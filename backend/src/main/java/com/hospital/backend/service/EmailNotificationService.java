package com.hospital.backend.service;

import com.hospital.backend.entity.Appointment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // COMMON EMAIL SENDING METHOD
    private void sendEmail(SimpleMailMessage message, String recipient) {

        try {
            System.out.println("Attempting to send email to: " + recipient);

            mailSender.send(message);

            System.out.println(
                    "EMAIL SENT SUCCESSFULLY TO: " + recipient);

        } catch (Exception e) {

            System.err.println(
                    "EMAIL SENDING FAILED TO: " + recipient);

            e.printStackTrace();
        }
    }

    // NEW APPOINTMENT CONFIRMATION
    public void sendAppointmentConfirmationEmail(
            Appointment appointment) {

        String patientEmail = appointment.getPatient().getEmail();

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(patientEmail);
        message.setFrom(fromEmail);

        message.setSubject(
                "Your CarePoint Appointment Is Confirmed");

        message.setText(
                "Dear " + appointment.getPatient().getName() + ",\n\n" +

                        "Your appointment at CarePoint Hospital has been successfully booked!\n\n" +

                        "APPOINTMENT DETAILS:\n" +
                        "Doctor: " + appointment.getDoctor().getName() + "\n" +
                        "Date: " + appointment.getAppointmentDate() + "\n" +
                        "Time: " + appointment.getStartTime() +
                        " - " + appointment.getEndTime() + "\n\n" +

                        "Please arrive a little early for your appointment.\n\n" +

                        "Thank you for choosing CarePoint Hospital.\n\n" +
                        "Regards,\n" +
                        "CarePoint Hospital");

        sendEmail(message, patientEmail);
    }

    // RESCHEDULED APPOINTMENT EMAIL
    public void sendRescheduledEmail(
            Appointment appointment,
            LocalDate oldDate,
            LocalTime oldStartTime,
            LocalTime oldEndTime) {

        String patientEmail = appointment.getPatient().getEmail();

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(patientEmail);
        message.setFrom(fromEmail);

        message.setSubject(
                "Your CarePoint Appointment Has Been Rescheduled");

        message.setText(
                "Dear " + appointment.getPatient().getName() + ",\n\n" +

                        "Your appointment at CarePoint has been updated.\n\n" +

                        "PREVIOUS APPOINTMENT:\n" +
                        "Date: " + oldDate + "\n" +
                        "Time: " + oldStartTime + " - " + oldEndTime + "\n\n" +

                        "UPDATED APPOINTMENT:\n" +
                        "Doctor: " + appointment.getDoctor().getName() + "\n" +
                        "Date: " + appointment.getAppointmentDate() + "\n" +
                        "Time: " + appointment.getStartTime() +
                        " - " + appointment.getEndTime() + "\n\n" +

                        "Please make a note of your updated appointment details.\n\n" +

                        "Thank you,\nCarePoint Hospital");

        sendEmail(message, patientEmail);
    }

    // CANCELLED APPOINTMENT EMAIL
    public void sendCancellationEmail(Appointment appointment) {

        String patientEmail = appointment.getPatient().getEmail();

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(patientEmail);
        message.setFrom(fromEmail);

        message.setSubject(
                "Your CarePoint Appointment Has Been Cancelled");

        message.setText(
                "Dear " + appointment.getPatient().getName() + ",\n\n" +

                        "We would like to inform you that your appointment has been cancelled.\n\n" +

                        "APPOINTMENT DETAILS:\n" +
                        "Doctor: " + appointment.getDoctor().getName() + "\n" +
                        "Date: " + appointment.getAppointmentDate() + "\n" +
                        "Time: " + appointment.getStartTime() +
                        " - " + appointment.getEndTime() + "\n\n" +

                        "If you would like to book another appointment, " +
                        "please visit CarePoint.\n\n" +

                        "Thank you,\nCarePoint Hospital");

        sendEmail(message, patientEmail);
    }
}