package fi.vladi.tarkastuspoytakirja.pdf

/** A stored signature can only fill an unsigned report for a matching controller. */
fun sameInspector(name: String, certificate: String, savedName: String, savedCertificate: String): Boolean =
    name.isNotBlank() && name.trim().equals(savedName.trim(), ignoreCase = true) &&
        (certificate.isBlank() || savedCertificate.isBlank() ||
            certificate.trim().equals(savedCertificate.trim(), ignoreCase = true))
