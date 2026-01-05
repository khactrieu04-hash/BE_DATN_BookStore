package com.devsoga.BookStore_V2.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import com.devsoga.BookStore_V2.enties.Email;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;



@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(Email email) {
  
        MimeMessage message = mailSender.createMimeMessage();
        try{
            MimeMessageHelper helper= new MimeMessageHelper(message, true);
            helper.setFrom("dangkhoinguyen1501@gmail.com");
            helper.setTo(email.getToEmail());
            helper.setSubject(email.getSubject());
            helper.setText(email.getBody(), true);
            mailSender.send(message);
        }catch(MessagingException e){
            e.printStackTrace();
        }
       
    }
     
}