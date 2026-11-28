package org.tauasa.fauxjpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.tauasa.faux.model.Address;

/**
 * A faux-person {@link Address}, stored as columns of the person's row.
 * Outside the US the street, state and postal code can be empty.
 */
@Embeddable
public class AddressEmbeddable {

    /**
     * Room for any postal code faux-person makes. Its longest, in the UAE, is
     * 11 characters, more than a US ZIP+4.
     */
    static final int POSTAL_CODE_LENGTH = 20;

    @Column(name = "street", nullable = false)
    private String street;

    @Column(name = "city", nullable = false)
    private String city;

    /** Two letters in the US; empty elsewhere. */
    @Column(name = "state", nullable = false, length = 2)
    private String state;

    @Column(name = "postal_code", nullable = false, length = POSTAL_CODE_LENGTH)
    private String postalCode;

    @Column(name = "country", nullable = false, length = 2)
    private String country;

    /** For JPA. */
    protected AddressEmbeddable() {
    }

    /**
     * Copies a faux-person address.
     *
     * @param a the address to store
     * @return the embeddable
     */
    public static AddressEmbeddable from(Address a) {
        AddressEmbeddable e = new AddressEmbeddable();
        e.street = a.street();
        e.city = a.city();
        e.state = a.state();
        e.postalCode = a.postalCode();
        e.country = a.country();
        return e;
    }

    /**
     * The stored address as a faux-person record.
     *
     * @return the address
     */
    public Address toAddress() {
        return new Address(street, city, state, postalCode, country);
    }
}
