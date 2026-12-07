const {createHash} = require("node:crypto");
const TRIAL_MS = 7 * 24 * 60 * 60 * 1000;
const LIVE_MS = 5 * 60 * 1000;
const uidKey = uid => createHash("sha256").update(uid,"utf8").digest("hex");

function requestedDuration(now, remainingMs, localTrialEndsAt) {
  if (remainingMs !== undefined && (!Number.isSafeInteger(remainingMs) || remainingMs <= 0))
    throw new Error("Invalid trial time");
  if (localTrialEndsAt !== undefined && (!Number.isSafeInteger(localTrialEndsAt) || localTrialEndsAt <= now))
    throw new Error("Invalid trial deadline");
  return Math.min(TRIAL_MS, remainingMs ?? TRIAL_MS,
    localTrialEndsAt === undefined ? TRIAL_MS : localTrialEndsAt - now);
}

function trialReceipt(uid, verifiedAt, record) {
  const end = record?.expiresAt ?? 0;
  if (record && (!Number.isSafeInteger(record.startedAt) || !Number.isSafeInteger(end) ||
      record.startedAt <= 0 || record.startedAt > verifiedAt || end <= record.startedAt || end - record.startedAt > TRIAL_MS))
    throw new Error("Invalid stored trial");
  return {uid, source:"trial", state:"TRIAL", eligible:end > verifiedAt,
    verifiedAt, offlineExpiresAt:end, expiresAt:end > verifiedAt ? Math.min(end, verifiedAt + LIVE_MS) : 0};
}

/** Server-only, account-keyed, immutable grant. Status never creates or extends a grant. */
async function accountTrial(db, uid, action, input = {}, now = Date.now()) {
  if (typeof uid !== "string" || !uid || !["start","status"].includes(action)) throw new Error("Invalid trial request");
  const ref = db.collection("premiumTrials").doc(uidKey(uid));
  if (action === "status") {
    const snapshot = await ref.get();
    return trialReceipt(uid, now, snapshot.exists ? snapshot.data() : null);
  }
  return db.runTransaction(async tx => {
    const current = await tx.get(ref);
    if (current.exists) return trialReceipt(uid, now, current.data());
    const length = requestedDuration(now, input.remainingMs, input.localTrialEndsAt);
    const record = {startedAt:now, expiresAt:now + length};
    tx.create(ref, record);
    return trialReceipt(uid, now, record);
  });
}

module.exports={accountTrial, requestedDuration, trialReceipt, TRIAL_MS, uidKey};
