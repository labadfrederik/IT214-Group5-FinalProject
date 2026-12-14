
package forms;

public class ConsultationForm extends CrudForm {

    public ConsultationForm() {
        super(
            "Consultation Records",
            "consultations",
            "consultation_id",

            new String[]{
                "appointment_id",
                "consultation_date",
                "diagnosis",
                "prescription",
                "status"
            },

            new String[]{
                "Appointment ID",
                "Date (YYYY-MM-DD)",
                "Diagnosis",
                "Prescription",
                "Status"
            }
        );
    }
}
