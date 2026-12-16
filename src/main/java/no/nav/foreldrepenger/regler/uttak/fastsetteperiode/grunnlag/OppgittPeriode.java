package no.nav.foreldrepenger.regler.uttak.fastsetteperiode.grunnlag;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class OppgittPeriode extends LukketPeriode {

    private final Stønadskontotype stønadskontotype;
    private final BigDecimal arbeidsprosent;
    private final Set<AktivitetIdentifikator> gradertAktiviteter;
    private final OverføringÅrsak overføringÅrsak;
    private final boolean flerbarnsdager;
    private final SamtidigUttaksprosent samtidigUttaksprosent;
    private final UtsettelseÅrsak utsettelseÅrsak;
    private final OppholdÅrsak oppholdÅrsak;
    private final boolean manglendeSøktPeriode;
    private final LocalDate senestMottattDato;
    private final LocalDate tidligstMottattDato;
    private final MorsAktivitet morsAktivitet;
    private final MorsStillingsprosent morsStillingsprosent; // Satt hvis saksbehandler har vurdert
    private final DokumentasjonVurdering dokumentasjonVurdering; // Satt hvis saksbehandler har vurdert
    private Set<AktivitetIdentifikator> aktiviteter = Set.of();

    private OppgittPeriode(Builder builder) {
        super(builder.fom, builder.tom);
        this.stønadskontotype = builder.stønadskontotype;
        this.arbeidsprosent = builder.arbeidsprosent;
        this.gradertAktiviteter = builder.gradertAktiviteter;
        this.overføringÅrsak = builder.overføringÅrsak;
        this.flerbarnsdager = builder.flerbarnsdager;
        this.samtidigUttaksprosent = builder.samtidigUttaksprosent;
        this.utsettelseÅrsak = builder.utsettelseÅrsak;
        this.oppholdÅrsak = builder.oppholdÅrsak;
        this.manglendeSøktPeriode = builder.manglendeSøktPeriode;
        this.senestMottattDato = builder.senestMottattDato;
        this.tidligstMottattDato = builder.tidligstMottattDato;
        this.morsAktivitet = builder.morsAktivitet;
        this.morsStillingsprosent = builder.morsStillingsprosent;
        this.dokumentasjonVurdering = builder.dokumentasjonVurdering;
    }

    public static UttakBuilder vanligPeriode(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom) {
        var builder = new Builder(fom, tom);
        builder.stønadskontotype = Objects.requireNonNull(stønadskontotype, "stønadskontotype");
        return builder;
    }

    public static UtsettelseBuilder utsettelse(LocalDate fom, LocalDate tom, UtsettelseÅrsak utsettelseÅrsak) {
        var builder = new Builder(fom, tom);
        builder.utsettelseÅrsak = Objects.requireNonNull(utsettelseÅrsak, "utsettelseÅrsak");
        return builder;
    }

    public static OverføringBuilder overføring(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom, OverføringÅrsak overføringÅrsak) {
        var builder = new Builder(fom, tom);
        builder.stønadskontotype = Objects.requireNonNull(stønadskontotype, "stønadskontotype");
        builder.overføringÅrsak = Objects.requireNonNull(overføringÅrsak, "overføringÅrsak");
        return builder;
    }

    public static OppholdBuilder opphold(LocalDate fom, LocalDate tom, OppholdÅrsak oppholdÅrsak) {
        var builder = new Builder(fom, tom);
        builder.oppholdÅrsak = Objects.requireNonNull(oppholdÅrsak, "oppholdÅrsak");
        builder.stønadskontotype = OppholdÅrsak.map(oppholdÅrsak);
        return builder;
    }

    /**
     * Stønadskontotype kan være null.
     */
    public static ManglendeSøktBuilder manglendeSøkt(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom) {
        var builder = new Builder(fom, tom);
        builder.stønadskontotype = stønadskontotype;
        builder.manglendeSøktPeriode = true;
        return builder;
    }

    public OppgittPeriode kopiMedNyPeriode(LocalDate nyFom, LocalDate nyTom) {
        var kopi = new Builder(this, nyFom, nyTom).build();
        kopi.aktiviteter = aktiviteter;
        return kopi;
    }

    public boolean erSøktGradering() {
        return arbeidsprosent != null && getArbeidsprosent().compareTo(BigDecimal.ZERO) > 0;
    }

    public Optional<LocalDate> getTidligstMottattDato() {
        return Optional.ofNullable(tidligstMottattDato);
    }

    public Optional<LocalDate> getSenestMottattDato() {
        return Optional.ofNullable(senestMottattDato);
    }

    public Set<AktivitetIdentifikator> getGradertAktiviteter() {
        return gradertAktiviteter;
    }

    public boolean erSøktGradering(AktivitetIdentifikator aktivitetIdentifikator) {
        for (var gradertAktivitet : gradertAktiviteter) {
            if (Objects.equals(gradertAktivitet, aktivitetIdentifikator)) {
                return true;
            }
        }
        return false;
    }

    public boolean harSøktOmOverføringAvKvote() {
        return overføringÅrsak != null;
    }

    public OverføringÅrsak getOverføringÅrsak() {
        return overføringÅrsak;
    }

    public boolean erSøktSamtidigUttak() {
        return getSamtidigUttaksprosent() != null;
    }

    public Stønadskontotype getStønadskontotype() {
        return stønadskontotype;
    }

    public BigDecimal getArbeidsprosent() {
        return arbeidsprosent;
    }

    public boolean isFlerbarnsdager() {
        return flerbarnsdager;
    }

    public SamtidigUttaksprosent getSamtidigUttaksprosent() {
        return samtidigUttaksprosent;
    }

    public UtsettelseÅrsak getUtsettelseÅrsak() {
        return utsettelseÅrsak;
    }

    public boolean isUtsettelse() {
        return getUtsettelseÅrsak() != null;
    }

    public Set<AktivitetIdentifikator> getAktiviteter() {
        if (aktiviteter.isEmpty()) {
            throw new IllegalStateException("Ingen aktiviteter i periode");
        }
        return aktiviteter;
    }

    public void setAktiviteter(Set<AktivitetIdentifikator> aktiviteter) {
        this.aktiviteter = aktiviteter;
    }

    public boolean isUtsettelsePga(UtsettelseÅrsak årsak) {
        return isUtsettelse() && årsak.equals(getUtsettelseÅrsak());
    }

    public OppholdÅrsak getOppholdÅrsak() {
        return oppholdÅrsak;
    }

    public boolean isOppholdPga(OppholdÅrsak årsak) {
        return isOpphold() && årsak.equals(getOppholdÅrsak());
    }

    public boolean isOpphold() {
        return getOppholdÅrsak() != null;
    }

    public boolean isManglendeSøktPeriode() {
        return manglendeSøktPeriode;
    }

    public MorsAktivitet getMorsAktivitet() {
        return morsAktivitet;
    }

    public boolean kanTrekkeAvMinsterett() {
        return !manglendeSøktPeriode && oppholdÅrsak == null && utsettelseÅrsak == null;
    }

    public boolean gjelderPeriodeMinsterett() {
        return kanTrekkeAvMinsterett();
    }

    public DokumentasjonVurdering getDokumentasjonVurdering() {
        return dokumentasjonVurdering;
    }

    public boolean kreverSammenhengendeUttak(LocalDate sammenhengendeUttakTomDato) {
        return !getFom().isAfter(sammenhengendeUttakTomDato);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        var that = (OppgittPeriode) o;
        return flerbarnsdager == that.flerbarnsdager && manglendeSøktPeriode == that.manglendeSøktPeriode && stønadskontotype == that.stønadskontotype
            && Objects.equals(arbeidsprosent, that.arbeidsprosent) && overføringÅrsak == that.overføringÅrsak && Objects.equals(samtidigUttaksprosent,
            that.samtidigUttaksprosent) && utsettelseÅrsak == that.utsettelseÅrsak && oppholdÅrsak == that.oppholdÅrsak && Objects.equals(
            senestMottattDato, that.senestMottattDato) && Objects.equals(tidligstMottattDato, that.tidligstMottattDato)
            && morsAktivitet == that.morsAktivitet && dokumentasjonVurdering == that.dokumentasjonVurdering;
    }

    @Override
    public int hashCode() {
        return Objects.hash(stønadskontotype, arbeidsprosent, overføringÅrsak, flerbarnsdager, samtidigUttaksprosent, utsettelseÅrsak, oppholdÅrsak,
            manglendeSøktPeriode, senestMottattDato, tidligstMottattDato, morsAktivitet, dokumentasjonVurdering);
    }

    @Override
    public String toString() {
        return "OppgittPeriode{" + "stønadskontotype=" + stønadskontotype + ", fom=" + getFom() + ", tom=" + getTom() + ", arbeidsprosent="
            + arbeidsprosent + ", gradertAktiviteter=" + gradertAktiviteter + ", overføringÅrsak=" + overføringÅrsak + ", manglendeSøktPeriode="
            + manglendeSøktPeriode + ", flerbarnsdager=" + flerbarnsdager + ", samtidigUttak=" + samtidigUttaksprosent + ", utsettelseÅrsak="
            + utsettelseÅrsak + ", oppholdÅrsak=" + oppholdÅrsak + ", senestMottattDato=" + senestMottattDato + ", tidligstMottattDato="
            + tidligstMottattDato + ", aktiviteter=" + aktiviteter + ", dokumentasjonVurdering=" + dokumentasjonVurdering + '}';
    }

    public MorsStillingsprosent getMorsStillingsprosent() {
        return morsStillingsprosent;
    }

    // Hver periodetype har sin egen builder, så kompilatoren hindrer felter som ikke hører til typen
    public interface UttakBuilder {
        UttakBuilder medGradering(BigDecimal arbeidsprosent, Set<AktivitetIdentifikator> gradertAktiviteter);

        UttakBuilder medSamtidigUttaksprosent(SamtidigUttaksprosent samtidigUttaksprosent);

        UttakBuilder medFlerbarnsdager(boolean flerbarnsdager);

        UttakBuilder medSenestMottattDato(LocalDate senestMottattDato);

        UttakBuilder medTidligstMottattDato(LocalDate tidligstMottattDato);

        UttakBuilder medMorsAktivitet(MorsAktivitet morsAktivitet);

        UttakBuilder medMorsStillingsprosent(MorsStillingsprosent morsStillingsprosent);

        UttakBuilder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering);

        OppgittPeriode build();
    }

    public interface OverføringBuilder {
        OverføringBuilder medGradering(BigDecimal arbeidsprosent, Set<AktivitetIdentifikator> gradertAktiviteter);

        OverføringBuilder medSenestMottattDato(LocalDate senestMottattDato);

        OverføringBuilder medTidligstMottattDato(LocalDate tidligstMottattDato);

        OverføringBuilder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering);

        OppgittPeriode build();
    }

    public interface UtsettelseBuilder {
        UtsettelseBuilder medSenestMottattDato(LocalDate senestMottattDato);

        UtsettelseBuilder medTidligstMottattDato(LocalDate tidligstMottattDato);

        UtsettelseBuilder medMorsAktivitet(MorsAktivitet morsAktivitet);

        UtsettelseBuilder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering);

        OppgittPeriode build();
    }

    public interface OppholdBuilder {
        OppholdBuilder medSenestMottattDato(LocalDate senestMottattDato);

        OppholdBuilder medTidligstMottattDato(LocalDate tidligstMottattDato);

        OppgittPeriode build();
    }

    public interface ManglendeSøktBuilder {
        OppgittPeriode build();
    }

    private static final class Builder implements UttakBuilder, OverføringBuilder, UtsettelseBuilder, OppholdBuilder, ManglendeSøktBuilder {

        private final LocalDate fom;
        private final LocalDate tom;
        private Stønadskontotype stønadskontotype;
        private BigDecimal arbeidsprosent;
        private Set<AktivitetIdentifikator> gradertAktiviteter = Set.of();
        private OverføringÅrsak overføringÅrsak;
        private boolean flerbarnsdager;
        private SamtidigUttaksprosent samtidigUttaksprosent;
        private UtsettelseÅrsak utsettelseÅrsak;
        private OppholdÅrsak oppholdÅrsak;
        private boolean manglendeSøktPeriode;
        private LocalDate senestMottattDato;
        private LocalDate tidligstMottattDato;
        private MorsAktivitet morsAktivitet;
        private MorsStillingsprosent morsStillingsprosent;
        private DokumentasjonVurdering dokumentasjonVurdering;

        private Builder(LocalDate fom, LocalDate tom) {
            this.fom = fom;
            this.tom = tom;
        }

        private Builder(OppgittPeriode fra, LocalDate fom, LocalDate tom) {
            this(fom, tom);
            this.stønadskontotype = fra.stønadskontotype;
            this.arbeidsprosent = fra.arbeidsprosent;
            this.gradertAktiviteter = fra.gradertAktiviteter;
            this.overføringÅrsak = fra.overføringÅrsak;
            this.flerbarnsdager = fra.flerbarnsdager;
            this.samtidigUttaksprosent = fra.samtidigUttaksprosent;
            this.utsettelseÅrsak = fra.utsettelseÅrsak;
            this.oppholdÅrsak = fra.oppholdÅrsak;
            this.manglendeSøktPeriode = fra.manglendeSøktPeriode;
            this.senestMottattDato = fra.senestMottattDato;
            this.tidligstMottattDato = fra.tidligstMottattDato;
            this.morsAktivitet = fra.morsAktivitet;
            this.morsStillingsprosent = fra.morsStillingsprosent;
            this.dokumentasjonVurdering = fra.dokumentasjonVurdering;
        }

        @Override
        public Builder medGradering(BigDecimal arbeidsprosent, Set<AktivitetIdentifikator> gradertAktiviteter) {
            this.arbeidsprosent = arbeidsprosent;
            this.gradertAktiviteter = Objects.requireNonNull(gradertAktiviteter, "gradertAktiviteter");
            return this;
        }

        @Override
        public Builder medSamtidigUttaksprosent(SamtidigUttaksprosent samtidigUttaksprosent) {
            this.samtidigUttaksprosent = samtidigUttaksprosent;
            return this;
        }

        @Override
        public Builder medFlerbarnsdager(boolean flerbarnsdager) {
            this.flerbarnsdager = flerbarnsdager;
            return this;
        }

        @Override
        public Builder medSenestMottattDato(LocalDate senestMottattDato) {
            this.senestMottattDato = senestMottattDato;
            return this;
        }

        @Override
        public Builder medTidligstMottattDato(LocalDate tidligstMottattDato) {
            this.tidligstMottattDato = tidligstMottattDato;
            return this;
        }

        @Override
        public Builder medMorsAktivitet(MorsAktivitet morsAktivitet) {
            this.morsAktivitet = morsAktivitet;
            return this;
        }

        @Override
        public Builder medMorsStillingsprosent(MorsStillingsprosent morsStillingsprosent) {
            this.morsStillingsprosent = morsStillingsprosent;
            return this;
        }

        @Override
        public Builder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering) {
            this.dokumentasjonVurdering = dokumentasjonVurdering;
            return this;
        }

        @Override
        public OppgittPeriode build() {
            return new OppgittPeriode(this);
        }
    }
}
