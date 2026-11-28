package org.tauasa.fauxjpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import org.tauasa.faux.model.Address;
import org.tauasa.faux.model.Company;

/**
 * A faux-person {@link Company}, stored once and shared by every person who
 * works there. Its domain is unique, so a marked company ({@code costco.example})
 * and the real one ({@code costco.com}) are different rows.
 */
@Entity
@Table(name = "company")
public class CompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "company_seq")
    @SequenceGenerator(name = "company_seq", sequenceName = "company_seq", allocationSize = 50)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    /**
     * The headquarters' street, empty in faux-person's data. Nullable, so
     * Hibernate can add the column to a database saved before it existed.
     */
    @Column(name = "street")
    private String street;

    @Column(name = "city", nullable = false)
    private String city;

    /** Two letters for a US company; empty for one in another country. */
    @Column(name = "state", nullable = false, length = 2)
    private String state;

    /** The headquarters' postal code, empty in faux-person's data. Nullable, as {@code street}. */
    @Column(name = "postal_code", length = AddressEmbeddable.POSTAL_CODE_LENGTH)
    private String postalCode;

    /**
     * ISO 3166-1 alpha-2. Nullable, so Hibernate can add the column to a
     * database saved before it existed; those rows are all US companies.
     */
    @Column(name = "country", length = 2)
    private String country;

    @Column(name = "domain", nullable = false, unique = true)
    private String domain;

    /** For JPA. */
    protected CompanyEntity() {
    }

    /**
     * Copies a faux-person company.
     *
     * @param c the company to store
     * @return a new, unsaved entity
     */
    public static CompanyEntity from(Company c) {
        CompanyEntity e = new CompanyEntity();
        Address a = c.address();
        e.name = c.name();
        e.street = a.street();
        e.city = a.city();
        e.state = a.state();
        e.postalCode = a.postalCode();
        e.country = a.country();
        e.domain = c.domain();
        return e;
    }

    /**
     * The stored company as a faux-person record. A column added after the
     * row was saved reads back as faux-person's value for it then: an empty
     * street and postal code, and the US.
     *
     * @return the company
     */
    public Company toCompany() {
        Address a = new Address(street == null ? "" : street, city, state,
                postalCode == null ? "" : postalCode, country == null ? "US" : country);
        return new Company(name, a, domain);
    }

    /**
     * The database id, or {@code null} before it's saved.
     *
     * @return the id
     */
    public Long getId() {
        return id;
    }

    /**
     * The company's web domain, which identifies it.
     *
     * @return the domain
     */
    public String getDomain() {
        return domain;
    }
}
