const test = require("node:test");
const assert = require("node:assert/strict");
const {verificationReceipt} = require("./policy");
test("offline proof ends at the verified Play period, while Drive lease stays short", () => {
    const verifiedAt = 50_000;
    const active = {uid:"u", state:"ACTIVE", eligible:true, expiresAt:3_000_000};
    assert.deepEqual(verificationReceipt(active,verifiedAt),
        {...active, expiresAt:350_000, offlineExpiresAt:3_000_000, verifiedAt});
    assert.equal(verificationReceipt({...active,expiresAt:55_000},verifiedAt).offlineExpiresAt,55_000);
    assert.equal(verificationReceipt({...active,eligible:false},verifiedAt).offlineExpiresAt,0);
});
