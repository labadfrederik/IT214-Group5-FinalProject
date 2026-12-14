package forms;

public class AppointmentForm extends CrudForm {
    public AppointmentForm() {
        super("Appointment Management", "appointments", "appointment_id",
            new String[]{"patient_id", "doctor_id", "appointment_date",
                         "appointment_time", "status"},
            new String[]{"Patient ID", "Doctor ID", "Date (YYYY-MM-DD)",
                         "Time (HH:MM:SS)", "Status (Pending/Confirmed/Completed/Cancelled)"});
    }
}
