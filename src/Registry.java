import java.util.ArrayList;
import java.util.List;

public class Registry {
    ArrayList<Suspect> Suspects=new ArrayList<>();
    ArrayList<Communication> Communications =new ArrayList<>();

    public void addSuspect(Suspect aSuspect) {
        Suspects.add(aSuspect);
    }
    public ArrayList<Suspect> getSuspects() {
        return Suspects;
    }

    public void addCommunication(Communication aCommunication) {
        Suspect S1 = null;
        Suspect S2 = null;
        Communications.add(aCommunication);

        for(Suspect S: Suspects) {
            if(S.phoneNumbers.contains(aCommunication.getNum1()))
                S1=S;

            if(S.phoneNumbers.contains(aCommunication.getNum2()))
                S2=S;
        }
        S1.addPartner(S2);
        S2.addPartner(S1);
    }

    public Suspect getSuspectWithMostPartners() {
        int max=-1;
        Suspect TopSuspect = null;
        for(Suspect aSuspect: Suspects) {
            if(max<aSuspect.phoneNumbers.size()) {
                max=aSuspect.phoneNumbers.size();
                TopSuspect=aSuspect;
            }

        }
        return TopSuspect;
    }

    public Suspect findSuspectByName(String name) {
        for (Suspect suspect : Suspects) {
            if (suspect.getName().equalsIgnoreCase(name)) {
                return suspect;
            }
        }
        return null;
    }

    public PhoneCall getLongestPhoneCallBetween(String number1, String number2) {
        PhoneCall PC = null,LongestPC = null;
        int max=-1;
        for (int i=0; i<15;i++){
            if (Communications.get(i).getClass()==PhoneCall.class) {
                if(Communications.get(i).getNum1().equals(number1)&&Communications.get(i).getNum2().equals(number2)) {
                    PC=(PhoneCall) Communications.get(i);
                    if(max<PC.getDuration()) {
                        max=PC.getDuration();
                        LongestPC=PC;
                    }
                }
            }
        }
        return LongestPC;
    }

    public ArrayList<SMS> getMessagesBetween(String number, List<String> suspectNumbers) {
        System.out.println("Searching messages for number: " + number);
        ArrayList<SMS> messages = new ArrayList<>();
        for (Communication comm : Communications) {
            if (comm instanceof SMS) {
                SMS sms = (SMS) comm;
                if ((suspectNumbers.contains(sms.getNum1()) && sms.getNum2().equals(number)) ||
                        (suspectNumbers.contains(sms.getNum2()) && sms.getNum1().equals(number))) {
                    System.out.println("Found SMS: " + sms.getMessage());
                    if (sms.getMessage().matches(".*\\b(Bomb|Attack|Explosives|Gun)\\b.*")) {
                        messages.add(sms);
                    }
                }
            }
        }
        System.out.println("Total suspicious messages found: " + messages.size());
        return messages;
    }




}