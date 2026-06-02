import java.util.*;

public class Suspect {
    private String name;
    private String codeName;
    private String city;
    ArrayList<String> phoneNumbers = new ArrayList<>();
    ArrayList<Suspect> partners = new ArrayList<>();

    public Suspect(String name, String nickname, String city) {
        this.name = name;
        this.codeName = nickname;
        this.city = city;
    }

    public void addNumber(String number) {
        phoneNumbers.add(number);
    }

    public ArrayList<String> getPhoneNumbers() {
        return phoneNumbers;
    }

    public String getName() {
        return name;
    }

    public String getCodeName() {
        return codeName;
    }


    public void addPartner(Suspect aSuspect) {
        if (!partners.contains(aSuspect)) {
            partners.add(aSuspect);
        }
    }

    public ArrayList<Suspect> getPartners() {
        return partners;
    }

    public boolean isConnectedTo(Suspect aSuspect) {
        return partners.contains(aSuspect);
    }

    public ArrayList<Suspect> getCommonPartners(Suspect aSuspect) {
        ArrayList<Suspect> commonPartners = new ArrayList<>(partners);
        commonPartners.retainAll(aSuspect.getPartners());
        return commonPartners;
    }

    public ArrayList<Suspect> getSuggestedPartners() {
        HashSet<Suspect> suggested = new HashSet<>();
        for (Suspect partner : partners) {
            for (Suspect partnersPartner : partner.getPartners()) {
                if (!partnersPartner.equals(this) && !partners.contains(partnersPartner)) {
                    suggested.add(partnersPartner);
                }
            }
        }
        return new ArrayList<>(suggested);
    }

    public void printPartners() {
        for (Suspect partner : partners) {
            System.out.println("Name: " + partner.getName());
            System.out.println("CodeName: " + partner.getCodeName());
        }
    }
}