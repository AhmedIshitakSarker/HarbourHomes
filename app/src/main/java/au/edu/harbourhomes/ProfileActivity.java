package au.edu.harbourhomes;

public final class ProfileActivity extends BaseActivity {
    @Override protected int step() { return 1; }
    @Override protected int layout() { return R.layout.screen_profile; }
    @Override protected int title() { return R.string.profile_title; }
    @Override protected int subtitle() { return R.string.profile_subtitle; }
    @Override protected void bind() {
        field(R.id.customer_name, "name"); field(R.id.phone, "phone");
        field(R.id.customer_email, "email"); field(R.id.address, "address"); field(R.id.licence, "licence");
        spinner(R.id.state, "state", Validation.STATES);
    }
    @Override protected void next() {
        capture();
        if (showErrors(Validation.profile(data))) advance();
    }
}
