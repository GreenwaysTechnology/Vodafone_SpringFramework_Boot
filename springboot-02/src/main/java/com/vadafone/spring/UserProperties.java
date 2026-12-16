package com.vadafone.spring;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

// Binds every property that starts with "users." to the fields of this class.
// users.name -> name, users.age -> age, users.address.street -> address.street
@Component
@ConfigurationProperties(prefix = "users")
public class UserProperties {

    private String name;
    private String email;
    private String city;
    private String state;
    private int age;                // "30" is converted to int
    private List<String> skills;    // comma-separated value becomes a List
    private Address address = new Address();   // nested users.address.* properties

    // Spring uses the setters to fill the fields, so they are required
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public static class Address {
        private String street;
        private String pincode;

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }

        public String getPincode() { return pincode; }
        public void setPincode(String pincode) { this.pincode = pincode; }

        @Override
        public String toString() {
            return "Address [street=" + street + ", pincode=" + pincode + "]";
        }
    }

    @Override
    public String toString() {
        return "UserProperties [name=" + name + ", email=" + email + ", city=" + city + ", state=" + state
                + ", age=" + age + ", skills=" + skills + ", address=" + address + "]";
    }
}
