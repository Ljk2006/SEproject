package org.example.model;

import java.util.Date;

/**
 * 读者实体类
 */
public class Reader {
    private String readerId;
    private String name;
    private Integer age;
    private String gender;
    private String idCard;
    private String phone;
    private Date registerDate;
    private String password;
    
    public Reader() {
    }
    
    public Reader(String readerId, String name, Integer age, String gender, String idCard, String phone, Date registerDate, String password) {
        this.readerId = readerId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.idCard = idCard;
        this.phone = phone;
        this.registerDate = registerDate;
        this.password = password;
    }
    
    public String getReaderId() {
        return readerId;
    }
    
    public void setReaderId(String readerId) {
        this.readerId = readerId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getAge() {
        return age;
    }
    
    public void setAge(Integer age) {
        this.age = age;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getIdCard() {
        return idCard;
    }
    
    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public Date getRegisterDate() {
        return registerDate;
    }
    
    public void setRegisterDate(Date registerDate) {
        this.registerDate = registerDate;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    @Override
    public String toString() {
        return "Reader{" +
                "readerId='" + readerId + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", idCard='" + idCard + '\'' +
                ", phone='" + phone + '\'' +
                ", registerDate=" + registerDate +
                '}';
    }
}

