package com.charity.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class Aid {
    public enum AidType {
    FINANCIAL,
    IN_KIND
}
   private int id;
   private BigDecimal amount;
   private AidType type;
   private String description;
   private LocalDate date;
   private List<Integer> beneficiaryIds;
   private List<Aid.DonationLink> donationLinks;
   public int getId() {
    return id;
}
public void setId(int id) {
    this.id = id;
}
public AidType getType() {
    return type;
}

public void setType(AidType type) {
    if (type == null) {
    throw new IllegalArgumentException("Aid type cannot be null");
}
      validateAmount(type, this.amount);
    this.type = type;
}

public BigDecimal getAmount() {
    return amount;
}

public void setAmount(BigDecimal amount) {
      validateAmount(type,amount);
    this.amount = amount;
}

public String getDescription() {
    return description;
}

public void setDescription(String description) {
    this.description = description;
}

public LocalDate getDate() {
    return date;
}

public void setDate(LocalDate date) {
    this.date = date;
}

public List<Integer> getBeneficiaryIds() {
    return beneficiaryIds;
}

public void setBeneficiaryIds(List<Integer> beneficiaryIds) {
    this.beneficiaryIds = beneficiaryIds == null
            ? new ArrayList<>()
            : new ArrayList<>(beneficiaryIds);
}

public List<Aid.DonationLink> getDonationLinks() {
    return donationLinks;
}

public void setDonationLinks(List<Aid.DonationLink> donationLinks) {
    this.donationLinks = donationLinks == null
            ? new ArrayList<>()
            : new ArrayList<>(donationLinks);
}
   
   public Aid() {
    this.beneficiaryIds = new ArrayList<>();
    this.donationLinks = new ArrayList<>();
}

public Aid( AidType type,BigDecimal amount,
           String description, LocalDate date,
           List<Integer> beneficiaryIds,
           List<Aid.DonationLink> donationLinks) {
    this();
    if (type == null) {
    throw new IllegalArgumentException("Aid type cannot be null");
}
validateAmount(type, amount);
    this.type=type;
    this.amount = amount;
    this.description = description;
    this.date = date;
    this.beneficiaryIds = beneficiaryIds == null
        ? new ArrayList<>()
        : new ArrayList<>(beneficiaryIds);

this.donationLinks = donationLinks == null
        ? new ArrayList<>()
        : new ArrayList<>(donationLinks);
}
private void validateAmount(AidType type, BigDecimal amount) {
    if (amount == null) {
        if (type == AidType.FINANCIAL) {
            throw new IllegalArgumentException(
                "Financial aid amount is required"
            );
        }
        return;
    }

    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
            "Amount must be greater than zero"
        );
    }
}
@Override
public String toString() {
    return "Aid{" +
            "id=" + id +
            ", type=" + type +
            ", amount=" + amount +
            ", description='" + description + '\'' +
            ", date=" + date +
            ", beneficiaryIds=" + beneficiaryIds +
            ", donationLinks=" + donationLinks +
            '}';
}
public void validateDonationLinksTotal() {

    if (type == null) {
        throw new IllegalArgumentException("Aid type is required");
    }

    validateAmount(type, amount);

    for (DonationLink link : donationLinks) {

        if (link == null || link.getDonationId() <= 0) {
            throw new IllegalArgumentException("Invalid donation link");
        }

        if (type == AidType.FINANCIAL &&
            link.getUsedAmount() == null) {

            throw new IllegalArgumentException(
                "Financial aid must have valid donation amounts"
            );
        }
    }

    if (type == AidType.FINANCIAL) {

        BigDecimal sum = calculateTotalUsedAmount();

        if (sum.compareTo(amount) > 0) {
            throw new IllegalArgumentException(
                "Total used donations cannot exceed aid amount"
            );
        }
    }
}
public BigDecimal calculateTotalUsedAmount() {

    BigDecimal sum = BigDecimal.ZERO;

    for (DonationLink link : donationLinks) {
        if (link.getUsedAmount() != null) {
            sum = sum.add(link.getUsedAmount());
        }
    }

    return sum;
}
public static class DonationLink {
    private int donationId;
    private BigDecimal usedAmount;
    public DonationLink() {
}

public DonationLink(int donationId, BigDecimal usedAmount) {
     validateDonationId(donationId);
    validateUsedAmount(usedAmount);
    this.donationId = donationId;
    this.usedAmount = usedAmount;
}
public int getDonationId() {
    return donationId;
}

public void setDonationId(int donationId) {
    validateDonationId(donationId);
    this.donationId = donationId;
}

public BigDecimal getUsedAmount() {
    return usedAmount;
}

public void setUsedAmount(BigDecimal usedAmount) {
    validateUsedAmount(usedAmount);
    this.usedAmount = usedAmount;
}
@Override
public String toString() {
    return "DonationLink{" +
            "donationId=" + donationId +
            ", usedAmount=" + usedAmount +
            '}';
}
private void validateDonationId(int donationId) {
    if (donationId <= 0) {
        throw new IllegalArgumentException(
            "Donation ID must be greater than zero"
        );
    }
}

private void validateUsedAmount(BigDecimal usedAmount) {
    if (usedAmount != null &&
        usedAmount.compareTo(BigDecimal.ZERO) <= 0) {

        throw new IllegalArgumentException(
            "Used amount must be greater than zero"
        );
    }
}
}
}