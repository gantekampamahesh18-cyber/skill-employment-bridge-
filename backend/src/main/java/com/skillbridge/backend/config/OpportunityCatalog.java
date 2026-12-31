package com.skillbridge.backend.config;

import java.util.List;

/** Career routes, not assertions that a vacancy is currently open. */
public final class OpportunityCatalog {
    private OpportunityCatalog() {}

    public record Route(String id, String title, String category, String branch, String description,
                        List<String> skills, String url, String source) {}

    private static Route core(String id, String title, String branch, String description, String... skills) {
        return new Route(id,title,"Core engineering",branch,description,List.of(skills),
            "https://ncs.gov.in/","National Career Service");
    }
    private static Route govt(String id, String title, String branch, String description, String url, String source, String... skills) {
        return new Route(id,title,"Government",branch,description,List.of(skills),url,source);
    }
    public static final List<Route> ROUTES=List.of(
        core("ece-vlsi","VLSI Design Engineer","ECE","Explore digital chip design and verification roles.","Verilog","Digital Electronics","VLSI","SystemVerilog"),
        core("ece-embedded","Embedded Systems Engineer","ECE","Develop firmware and integrate microcontrollers with hardware.","Embedded C","Microcontrollers","RTOS","UART"),
        core("ece-telecom","Telecom Network Engineer","ECE","Work on communication networks and network troubleshooting.","Networking","RF Basics","Communication Systems","Linux"),
        core("ece-test","Electronics Test Engineer","ECE","Plan board testing and diagnose electronic circuits.","PCB Design","Oscilloscope","Analog Electronics","Testing"),
        core("ece-signal","Signal Processing Engineer","ECE","Explore digital filtering and signal analysis roles.","DSP","MATLAB","Python","Signals and Systems"),
        core("ece-iot","IoT Engineer","ECE","Connect sensors and devices to networked applications.","Microcontrollers","MQTT","Embedded C","Networking"),
        core("me-design","Mechanical Design Engineer","Mechanical","Develop component designs and engineering drawings.","SolidWorks","AutoCAD","GD&T","Mechanical Design"),
        core("me-production","Production Engineer","Mechanical","Support manufacturing processes and production planning.","Manufacturing","CNC","Lean Manufacturing","Quality Control"),
        core("me-thermal","Thermal Engineer","Mechanical","Analyze heat transfer and cooling systems.","Thermodynamics","Heat Transfer","ANSYS","Fluid Mechanics"),
        core("me-maintenance","Maintenance Engineer","Mechanical","Plan equipment maintenance and reliability checks.","Preventive Maintenance","Hydraulics","Root Cause Analysis","Mechanical Systems"),
        core("me-quality","Quality Engineer","Mechanical","Inspect components and improve manufacturing quality.","Quality Control","Six Sigma","Metrology","GD&T"),
        core("me-automation","Industrial Automation Engineer","Mechanical","Integrate automated machinery into production lines.","PLC","Robotics","Sensors","Manufacturing"),
        core("eee-power","Power Systems Engineer","EEE","Analyze electrical networks and power system operation.","Power Systems","ETAP","Electrical Machines","Load Flow Analysis"),
        core("eee-control","Control Systems Engineer","EEE","Develop and test industrial control strategies.","Control Systems","MATLAB","PLC","SCADA"),
        core("eee-solar","Solar PV Engineer","EEE","Explore solar system design and performance analysis.","Solar PV","Electrical Design","AutoCAD","Power Systems"),
        core("eee-plant","Electrical Maintenance Engineer","EEE","Support electrical equipment maintenance and testing.","Electrical Machines","Preventive Maintenance","Switchgear","Electrical Safety"),
        core("eee-drives","Electrical Drives Engineer","EEE","Work on motor drives and power conversion systems.","Power Electronics","Electrical Machines","MATLAB","Motor Drives"),
        core("eee-grid","Protection Engineer","EEE","Explore protection schemes and relay coordination.","Power Systems","Relay Protection","ETAP","Switchgear"),
        govt("rrb-je","Railway Junior Engineer (JE)","Technical","RRB technical recruitment route. Check the notification for accepted diplomas or degrees and disciplines.","https://rrb.indianrailways.gov.in/","Railway Recruitment Boards","Electrical Machines","Mechanical Design","Electronics","Engineering Mathematics"),
        govt("rrb-alp","Railway Assistant Loco Pilot (ALP)","Technical","Railway operating role. Check trade qualifications, medical standards and the current notice.","https://www.rrbapply.gov.in/","RRB Apply","Electrical Machines","Mechanical Systems","Reasoning"),
        govt("rrb-technician","Railway Technician","Technical","Explore railway maintenance technician recruitment. Trade and grade requirements vary.","https://rrb.indianrailways.gov.in/","Railway Recruitment Boards","Electronics","Electrical Machines","Preventive Maintenance"),
        govt("rrb-ntpc","Railway NTPC","General","Explore non-technical railway recruitment at graduate and undergraduate levels.","https://www.rrbapply.gov.in/","RRB Apply","Quantitative Aptitude","Reasoning","General Awareness"),
        govt("tn-group1","TNPSC Group I","State services","Tamil Nadu state services examination route. Review service-specific eligibility and notifications.","https://www.tnpsc.gov.in/","Tamil Nadu Public Service Commission","General Awareness","Current Affairs","Reasoning"),
        govt("ts-group1","TGPSC Group I","State services","Telangana state Group I services route. Check the commission for notifications and eligibility.","https://www.tspsc.gov.in/","Telangana Public Service Commission","General Awareness","Current Affairs","Reasoning"),
        govt("ap-group1","APPSC Group I","State services","Andhra Pradesh state services route. Verify qualifications and local requirements with APPSC.","https://psc.ap.gov.in/","Andhra Pradesh Public Service Commission","General Awareness","Current Affairs","Reasoning"),
        govt("ssc-cgl","SSC CGL","General","Central government graduate-level recruitment route. Post eligibility varies.","https://ssc.gov.in/","Staff Selection Commission","Quantitative Aptitude","Reasoning","English"),
        govt("ssc-je","SSC Junior Engineer","Technical","Central government junior engineering recruitment route. Check eligible disciplines in the notice.","https://ssc.gov.in/","Staff Selection Commission","Electrical Machines","Mechanical Design","Engineering Mathematics"),
        govt("upsc-ese","UPSC Engineering Services","Technical","Engineering services examination route. Check the notified engineering disciplines and eligibility.","https://upsc.gov.in/","Union Public Service Commission","Engineering Mathematics","Electrical Machines","Mechanical Design"),
        govt("upsc-cse","UPSC Civil Services","General","Civil services examination route. Consult UPSC for eligibility and examination stages.","https://upsc.gov.in/","Union Public Service Commission","Current Affairs","General Awareness","Reasoning")
    );
}
