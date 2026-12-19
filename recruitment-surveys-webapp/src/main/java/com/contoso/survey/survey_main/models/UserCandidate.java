package com.contoso.survey.survey_main.models;

import java.util.UUID;

import com.azure.spring.data.cosmos.core.mapping.Container;
import com.fasterxml.jackson.annotation.JsonProperty;

@Container(containerName = "resume_structured_container")
public class UserCandidate {

    @JsonProperty("id")
    private String id = UUID.randomUUID().toString();

    @JsonProperty("personal")
    private Personal personal;

    @JsonProperty("educacion")
    private Educacion educacion;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Personal getPersonal() {
        return personal;
    }

    public void setPersonal(Personal personal) {
        this.personal = personal;
    }

    public Educacion getEducacion() {
        return educacion;
    }

    public void setEducacion(Educacion educacion) {
        this.educacion = educacion;
    }

    public String getName() {
        return personal != null ? personal.getFullName() : null;
    }

    public void setName(String name) {
        if (personal == null) personal = new Personal();
        personal.setFullName(name);
    }

    public String getCity() {
        return personal != null ? personal.getCity() : null;
    }

    public void setCity(String city) {
        if (personal == null) personal = new Personal();
        personal.setCity(city);
    }

    public String getAddress() {
        return personal != null ? personal.getAddress() : null;
    }

    public void setAddress(String address) {
        if (personal == null) personal = new Personal();
        personal.setAddress(address);
    }

    public int getAge() {
        return personal != null ? personal.getAge() : 0;
    }

    public void setAge(int age) {
        if (personal == null) personal = new Personal();
        personal.setAge(age);
    }

    public String getNacionality() {
        return personal != null ? personal.getNacionality() : null;
    }

    public void setNacionality(String nacionality) {
        if (personal == null) personal = new Personal();
        personal.setNacionality(nacionality);
    }

    public String getNumberId() {
        return personal != null ? personal.getIdNumber() : null;
    }

    public void setNumberId(String numberId) {
        if (personal == null) personal = new Personal();
        personal.setIdNumber(numberId);
    }

    public String getPhone() {
        return personal != null ? personal.getPhone() : null;
    }

    public void setPhone(String phone) {
        if (personal == null) personal = new Personal();
        personal.setPhone(phone);
    }

    public String getVehicle() {
        return personal != null ? personal.getVehicle() : null;
    }

    public void setVehicle(String vehicle) {
        if (personal == null) personal = new Personal();
        personal.setVehicle(vehicle);
    }

    public String getEducationLevel() {
        return educacion != null ? educacion.getLevel() : null;
    }

    public void setEducationLevel(String level) {
        if (educacion == null) educacion = new Educacion();
        educacion.setLevel(level);
    }

    public String getEducationInstitution() {
        return educacion != null ? educacion.getInstitution() : null;
    }

    public void setEducationInstitution(String institution) {
        if (educacion == null) educacion = new Educacion();
        educacion.setInstitution(institution);
    }

    // Nested class for Personal
    public static class Personal {
        @JsonProperty("nombre_completo")
        private String fullName;

        @JsonProperty("ciudad")
        private String city;

        @JsonProperty("direccion")
        private String address;

        @JsonProperty("edad")
        private int age;

        @JsonProperty("Nacionalidad")
        private String nacionality;

        @JsonProperty("cedula")
        private String idNumber;

        @JsonProperty("telefono")
        private String phone;

        @JsonProperty("vehiculo")
        private String vehicle;

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getCity() {
            return city;
        }

        public void setCity(String city) {
            this.city = city;
        }

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public String getNacionality() {
            return nacionality;
        }

        public void setNacionality(String nacionality) {
            this.nacionality = nacionality;
        }

        public String getIdNumber() {
            return idNumber;
        }

        public void setIdNumber(String idNumber) {
            this.idNumber = idNumber;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getVehicle() {
            return vehicle;
        }

        public void setVehicle(String vehicle) {
            this.vehicle = vehicle;
        }
    }

    public static class Educacion {
        @JsonProperty("nivel")
        private String level;

        @JsonProperty("institucion")
        private String institution;

        @JsonProperty("año")
        private String year;

        public String getLevel() {
            return level;
        }

        public void setLevel(String level) {
            this.level = level;
        }

        public String getInstitution() {
            return institution;
        }

        public void setInstitution(String institution) {
            this.institution = institution;
        }

        public String getYear() {
            return year;
        }

        public void setYear(String year) {
            this.year = year;
        }
    }
}