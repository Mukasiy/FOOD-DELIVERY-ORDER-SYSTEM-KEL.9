import java.time.LocalDate;

public class Member {

    private String memberId;
    private String name;
    private String phone;
    private LocalDate expiredDate;

    public Member(String memberId, String name, String phone, LocalDate expiredDate) {
        this.memberId = memberId;
        this.name = name;
        this.phone = phone;
        this.expiredDate = expiredDate;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public LocalDate getExpiredDate() {
        return expiredDate;
    }

    public boolean isActive(){
        return expiredDate.isAfter(LocalDate.now());
    }
}
