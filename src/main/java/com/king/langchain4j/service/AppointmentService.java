package com.king.langchain4j.service;
 
import com.baomidou.mybatisplus.extension.service.IService;
import com.king.langchain4j.entity.Appointment;
 
public interface AppointmentService extends IService<Appointment> {
    Appointment getOne(Appointment appointment);
}