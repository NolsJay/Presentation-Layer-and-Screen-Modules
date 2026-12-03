package com.fixfinder.app.utils;

import com.fixfinder.app.models.AppNotification;
import com.fixfinder.app.models.Favorite;
import com.fixfinder.app.models.RepairConcern;
import com.fixfinder.app.models.Review;
import com.fixfinder.app.models.ServiceCategory;
import com.fixfinder.app.models.ServiceProvider;
import com.fixfinder.app.models.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class SampleData {

    public static List<ServiceCategory> getCategories() {
        List<ServiceCategory> list = new ArrayList<>();

        ServiceCategory c1 = new ServiceCategory();
        c1.setCategoryId("phone_repair");
        c1.setCategoryName("Phone Repair");
        c1.setDescription("Smartphone screen, battery & charging port fixes");
        c1.setIconKey("phone");
        c1.setSortOrder(1);
        list.add(c1);

        ServiceCategory c2 = new ServiceCategory();
        c2.setCategoryId("laptop_computer_repair");
        c2.setCategoryName("Laptop & PC");
        c2.setDescription("Hardware, software, virus removal & upgrades");
        c2.setIconKey("laptop");
        c2.setSortOrder(2);
        list.add(c2);

        ServiceCategory c3 = new ServiceCategory();
        c3.setCategoryId("appliance_repair");
        c3.setCategoryName("Appliance Repair");
        c3.setDescription("Refrigerators, washing machines & AC units");
        c3.setIconKey("appliance");
        c3.setSortOrder(3);
        list.add(c3);

        ServiceCategory c4 = new ServiceCategory();
        c4.setCategoryId("motorcycle_repair");
        c4.setCategoryName("Motorcycle Repair");
        c4.setDescription("Tune-ups, brakes, engine & tire services");
        c4.setIconKey("motorcycle");
        c4.setSortOrder(4);
        list.add(c4);

        ServiceCategory c5 = new ServiceCategory();
        c5.setCategoryId("plumbing_services");
        c5.setCategoryName("Plumbing");
        c5.setDescription("Leak repairs, pipe installations & clogged drains");
        c5.setIconKey("plumbing");
        c5.setSortOrder(5);
        list.add(c5);

        ServiceCategory c6 = new ServiceCategory();
        c6.setCategoryId("electrical_services");
        c6.setCategoryName("Electrical");
        c6.setDescription("Wiring, breaker box, lighting & outlets");
        c6.setIconKey("electrical");
        c6.setSortOrder(6);
        list.add(c6);

        ServiceCategory c7 = new ServiceCategory();
        c7.setCategoryId("automotive_repair");
        c7.setCategoryName("Automotive");
        c7.setDescription("Car maintenance, brakes, oil change & diagnostics");
        c7.setIconKey("car");
        c7.setSortOrder(7);
        list.add(c7);

        ServiceCategory c8 = new ServiceCategory();
        c8.setCategoryId("other_maintenance");
        c8.setCategoryName("General Maintenance");
        c8.setDescription("Handyman, carpentry & home maintenance");
        c8.setIconKey("tools");
        c8.setSortOrder(8);
        list.add(c8);

        return list;
    }

    public static List<ServiceProvider> getProviders() {
        List<ServiceProvider> list = new ArrayList<>();

        ServiceProvider p1 = new ServiceProvider();
        p1.setProviderId("p1");
        p1.setProviderName("Apex Tech & Phone Fix");
        p1.setDescription("Certified technicians specializing in iPhone, Samsung screen replacements, battery repairs, and motherboard diagnostics.");
        p1.setLocation("Downtown Tech Plaza, 4th St");
        p1.setContactNumber("+1 (555) 234-5678");
        p1.setOperatingHours("8:00 AM - 7:00 PM");
        p1.setStatus("available");
        p1.setVerified(true);
        p1.setVerificationStatus("approved");
        p1.setAverageRating(4.9);
        p1.setReviewCount(128);
        p1.setCategoryIds(Arrays.asList("phone_repair", "laptop_computer_repair"));
        p1.setServiceNames(Arrays.asList("OLED Screen Replacement", "Battery Upgrade", "Water Damage Recovery", "Charging Port Fix"));
        list.add(p1);

        ServiceProvider p2 = new ServiceProvider();
        p2.setProviderId("p2");
        p2.setProviderName("ProCare Appliance Services");
        p2.setDescription("Fast home visits for refrigerator repair, washing machine maintenance, inverter AC servicing, and microwave fixes.");
        p2.setLocation("Westside Commerce Hub");
        p2.setContactNumber("+1 (555) 876-5432");
        p2.setOperatingHours("8:30 AM - 6:00 PM");
        p2.setStatus("available");
        p2.setVerified(true);
        p2.setVerificationStatus("approved");
        p2.setAverageRating(4.7);
        p2.setReviewCount(95);
        p2.setCategoryIds(Arrays.asList("appliance_repair", "electrical_services"));
        p2.setServiceNames(Arrays.asList("AC Cleaning & Refill", "Fridge Compressor Repair", "Washer Motor Fix"));
        list.add(p2);

        ServiceProvider p3 = new ServiceProvider();
        p3.setProviderId("p3");
        p3.setProviderName("Master Flow Plumbing & Emergency");
        p3.setDescription("24/7 emergency plumbing repair, pipe leak detection, water heater installation, and clogged drain solutions.");
        p3.setLocation("Northside Central District");
        p3.setContactNumber("+1 (555) 345-6789");
        p3.setOperatingHours("Open 24/7");
        p3.setStatus("available");
        p3.setVerified(true);
        p3.setVerificationStatus("approved");
        p3.setAverageRating(4.8);
        p3.setReviewCount(64);
        p3.setCategoryIds(Arrays.asList("plumbing_services", "other_maintenance"));
        p3.setServiceNames(Arrays.asList("Pipe Leak Repair", "Drain Unclogging", "Water Heater Installation"));
        list.add(p3);

        ServiceProvider p4 = new ServiceProvider();
        p4.setProviderId("p4");
        p4.setProviderName("MotoExpert Garage");
        p4.setDescription("Expert motorcycle mechanic for engine overhauls, brake pad replacements, oil changes, and custom tuning.");
        p4.setLocation("South Industrial Park");
        p4.setContactNumber("+1 (555) 987-6543");
        p4.setOperatingHours("9:00 AM - 6:00 PM");
        p4.setStatus("available");
        p4.setVerified(true);
        p4.setVerificationStatus("approved");
        p4.setAverageRating(4.6);
        p4.setReviewCount(42);
        p4.setCategoryIds(Arrays.asList("motorcycle_repair", "automotive_repair"));
        p4.setServiceNames(Arrays.asList("Engine Tune-Up", "Brake Pad Change", "Tire Replacement"));
        list.add(p4);

        ServiceProvider p5 = new ServiceProvider();
        p5.setProviderId("p5");
        p5.setProviderName("BrightSpark Electrical Solutions");
        p5.setDescription("Residential and commercial electrical contractors. Short circuit troubleshooting, lighting, and panel upgrades.");
        p5.setLocation("Eastside Business Center");
        p5.setContactNumber("+1 (555) 456-7890");
        p5.setOperatingHours("8:00 AM - 5:00 PM");
        p5.setStatus("available");
        p5.setVerified(false);
        p5.setVerificationStatus("pending");
        p5.setAverageRating(4.5);
        p5.setReviewCount(31);
        p5.setCategoryIds(Arrays.asList("electrical_services"));
        p5.setServiceNames(Arrays.asList("Wiring Repair", "Circuit Breaker Upgrade", "Smart Light Fitting"));
        list.add(p5);

        return list;
    }

    public static List<RepairConcern> getConcerns() {
        List<RepairConcern> list = new ArrayList<>();

        RepairConcern c1 = new RepairConcern();
        c1.setConcernId("c1");
        c1.setConcernCode("RC-9041");
        c1.setConcernTitle("iPhone 13 Screen Replacement");
        c1.setCategoryName("Phone Repair");
        c1.setProviderName("Apex Tech & Phone Fix");
        c1.setDescription("Cracked front glass panel after accidental drop. Display is flickering.");
        c1.setPreferredLocation("Home Visit - 123 Tech Avenue");
        c1.setContactInfo("+1 (555) 019-2834");
        c1.setStatus("In Progress");
        c1.setDateSubmitted(new Date(System.currentTimeMillis() - 86400000L));
        list.add(c1);

        RepairConcern c2 = new RepairConcern();
        c2.setConcernId("c2");
        c2.setConcernCode("RC-8812");
        c2.setConcernTitle("AC Cooling Unit Inspection");
        c2.setCategoryName("Appliance Repair");
        c2.setProviderName("ProCare Appliance Services");
        c2.setDescription("Split type AC blowing warm air and making a vibrating noise.");
        c2.setPreferredLocation("123 Tech Avenue, Apt 4B");
        c2.setContactInfo("+1 (555) 019-2834");
        c2.setStatus("Pending");
        c2.setDateSubmitted(new Date(System.currentTimeMillis() - 172800000L));
        list.add(c2);

        RepairConcern c3 = new RepairConcern();
        c3.setConcernId("c3");
        c3.setConcernCode("RC-7540");
        c3.setConcernTitle("Kitchen Sink Leak Repair");
        c3.setCategoryName("Plumbing");
        c3.setProviderName("Master Flow Plumbing");
        c3.setDescription("Water dripping under the sink cabinet.");
        c3.setPreferredLocation("123 Tech Avenue, Apt 4B");
        c3.setContactInfo("+1 (555) 019-2834");
        c3.setStatus("Completed");
        c3.setDateSubmitted(new Date(System.currentTimeMillis() - 604800000L));
        list.add(c3);

        return list;
    }

    public static List<Review> getReviews(String providerId) {
        List<Review> list = new ArrayList<>();

        Review r1 = new Review();
        r1.setReviewId("r1");
        r1.setUserName("Sarah Jenkins");
        r1.setRating(5);
        r1.setComment("Fixed my screen in less than 45 minutes! Professional service and very transparent pricing.");
        r1.setReviewDate(new Date(System.currentTimeMillis() - 259200000L));
        list.add(r1);

        Review r2 = new Review();
        r2.setReviewId("r2");
        r2.setUserName("David Miller");
        r2.setRating(5);
        r2.setComment("Great technical expertise. They diagnosed the motherboard issue quickly.");
        r2.setReviewDate(new Date(System.currentTimeMillis() - 518400000L));
        list.add(r2);

        Review r3 = new Review();
        r3.setReviewId("r3");
        r3.setUserName("Elena Rostova");
        r3.setRating(4);
        r3.setComment("Clean shop and friendly staff. Highly recommended for quick gadget repairs.");
        r3.setReviewDate(new Date(System.currentTimeMillis() - 1036800000L));
        list.add(r3);

        return list;
    }

    public static List<AppNotification> getNotifications() {
        List<AppNotification> list = new ArrayList<>();

        AppNotification n1 = new AppNotification();
        n1.setNotificationId("n1");
        n1.setTitle("Concern Update");
        n1.setMessage("Your concern #RC-9041 is now IN PROGRESS by Apex Tech & Phone Fix.");
        n1.setType("concern");
        n1.setRead(false);
        n1.setCreatedAt(new Date(System.currentTimeMillis() - 3600000L));
        list.add(n1);

        AppNotification n2 = new AppNotification();
        n2.setNotificationId("n2");
        n2.setTitle("Provider Verified");
        n2.setMessage("Apex Tech & Phone Fix has been verified by FixFinder Administration.");
        n2.setType("system");
        n2.setRead(true);
        n2.setCreatedAt(new Date(System.currentTimeMillis() - 86400000L));
        list.add(n2);

        AppNotification n3 = new AppNotification();
        n3.setNotificationId("n3");
        n3.setTitle("Welcome to FixFinder");
        n3.setMessage("Explore trusted repair service providers in your neighborhood!");
        n3.setType("promo");
        n3.setRead(true);
        n3.setCreatedAt(new Date(System.currentTimeMillis() - 172800000L));
        list.add(n3);

        return list;
    }

    public static User getSampleUser() {
        User user = new User();
        user.setUserId("usr_1001");
        user.setFullName("Alex Morgan");
        user.setEmail("alex.morgan@example.com");
        user.setPhoneNumber("+1 (555) 019-2834");
        user.setAddress("123 Tech Avenue, Apt 4B, Metro City");
        user.setRole("customer");
        user.setActive(true);
        return user;
    }
}
