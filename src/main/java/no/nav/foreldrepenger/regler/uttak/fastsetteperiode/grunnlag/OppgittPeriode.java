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

    private OppgittPeriode(Builder<?> builder) {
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

    private OppgittPeriode(OppgittPeriode fra, LocalDate fom, LocalDate tom) {
        super(fom, tom);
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
        this.aktiviteter = fra.aktiviteter;
    }

    public static UttakBuilder vanligPeriode(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom) {
        return new UttakBuilder(stønadskontotype, fom, tom);
    }

    public static UtsettelseBuilder utsettelse(LocalDate fom, LocalDate tom, UtsettelseÅrsak utsettelseÅrsak) {
        return new UtsettelseBuilder(fom, tom, utsettelseÅrsak);
    }

    public static OverføringBuilder overføring(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom, OverføringÅrsak overføringÅrsak) {
        return new OverføringBuilder(stønadskontotype, fom, tom, overføringÅrsak);
    }

    public static OppholdBuilder opphold(LocalDate fom, LocalDate tom, OppholdÅrsak oppholdÅrsak) {
        return new OppholdBuilder(fom, tom, oppholdÅrsak);
    }

    /**
     * Stønadskontotype kan være null.
     */
    public static OppgittPeriode manglendeSøkt(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom) {
        return new ManglendeSøktBuilder(stønadskontotype, fom, tom).build();
    }

    public OppgittPeriode kopiMedNyPeriode(LocalDate nyFom, LocalDate nyTom) {
        return new OppgittPeriode(this, nyFom, nyTom);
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

    /**
     * Felles for alle periodetyper. Hver periodetype har sin egen subklasse med bare de feltene som hører til typen.
     */
    public abstract static class Builder<B extends Builder<B>> {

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

        // Privat konstruktør: bare subklassene i OppgittPeriode kan arve
        private Builder(LocalDate fom, LocalDate tom) {
            this.fom = fom;
            this.tom = tom;
        }

        public B medSenestMottattDato(LocalDate senestMottattDato) {
            this.senestMottattDato = senestMottattDato;
            return self();
        }

        public B medTidligstMottattDato(LocalDate tidligstMottattDato) {
            this.tidligstMottattDato = tidligstMottattDato;
            return self();
        }

        public OppgittPeriode build() {
            return new OppgittPeriode(this);
        }

        // Trygt fordi alle subklasser er deklarert som X extends Builder<X>
        @SuppressWarnings("unchecked")
        private B self() {
            return (B) this;
        }
    }

    public static final class UttakBuilder extends Builder<UttakBuilder> {

        private UttakBuilder(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom) {
            super(fom, tom);
            super.stønadskontotype = Objects.requireNonNull(stønadskontotype, "stønadskontotype");
        }

        public UttakBuilder medGradering(BigDecimal arbeidsprosent, Set<AktivitetIdentifikator> gradertAktiviteter) {
            super.arbeidsprosent = arbeidsprosent;
            super.gradertAktiviteter = Objects.requireNonNull(gradertAktiviteter, "gradertAktiviteter");
            return this;
        }

        public UttakBuilder medSamtidigUttaksprosent(SamtidigUttaksprosent samtidigUttaksprosent) {
            super.samtidigUttaksprosent = samtidigUttaksprosent;
            return this;
        }

        public UttakBuilder medFlerbarnsdager(boolean flerbarnsdager) {
            super.flerbarnsdager = flerbarnsdager;
            return this;
        }

        public UttakBuilder medMorsAktivitet(MorsAktivitet morsAktivitet) {
            super.morsAktivitet = morsAktivitet;
            return this;
        }

        public UttakBuilder medMorsStillingsprosent(MorsStillingsprosent morsStillingsprosent) {
            super.morsStillingsprosent = morsStillingsprosent;
            return this;
        }

        public UttakBuilder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering) {
            super.dokumentasjonVurdering = dokumentasjonVurdering;
            return this;
        }
    }

    public static final class OverføringBuilder extends Builder<OverføringBuilder> {

        private OverføringBuilder(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom, OverføringÅrsak overføringÅrsak) {
            super(fom, tom);
            super.stønadskontotype = Objects.requireNonNull(stønadskontotype, "stønadskontotype");
            super.overføringÅrsak = Objects.requireNonNull(overføringÅrsak, "overføringÅrsak");
        }

        public OverføringBuilder medGradering(BigDecimal arbeidsprosent, Set<AktivitetIdentifikator> gradertAktiviteter) {
            super.arbeidsprosent = arbeidsprosent;
            super.gradertAktiviteter = Objects.requireNonNull(gradertAktiviteter, "gradertAktiviteter");
            return this;
        }

        public OverføringBuilder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering) {
            super.dokumentasjonVurdering = dokumentasjonVurdering;
            return this;
        }
    }

    public static final class UtsettelseBuilder extends Builder<UtsettelseBuilder> {

        private UtsettelseBuilder(LocalDate fom, LocalDate tom, UtsettelseÅrsak utsettelseÅrsak) {
            super(fom, tom);
            super.utsettelseÅrsak = Objects.requireNonNull(utsettelseÅrsak, "utsettelseÅrsak");
        }

        public UtsettelseBuilder medMorsAktivitet(MorsAktivitet morsAktivitet) {
            super.morsAktivitet = morsAktivitet;
            return this;
        }

        public UtsettelseBuilder medDokumentasjonVurdering(DokumentasjonVurdering dokumentasjonVurdering) {
            super.dokumentasjonVurdering = dokumentasjonVurdering;
            return this;
        }
    }

    public static final class OppholdBuilder extends Builder<OppholdBuilder> {

        private OppholdBuilder(LocalDate fom, LocalDate tom, OppholdÅrsak oppholdÅrsak) {
            super(fom, tom);
            super.oppholdÅrsak = Objects.requireNonNull(oppholdÅrsak, "oppholdÅrsak");
            super.stønadskontotype = OppholdÅrsak.map(oppholdÅrsak);
        }
    }

    private static final class ManglendeSøktBuilder extends Builder<ManglendeSøktBuilder> {

        private ManglendeSøktBuilder(Stønadskontotype stønadskontotype, LocalDate fom, LocalDate tom) {
            super(fom, tom);
            super.stønadskontotype = stønadskontotype;
            super.manglendeSøktPeriode = true;
        }
    }
}
