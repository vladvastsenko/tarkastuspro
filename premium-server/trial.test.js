const test = require("node:test");
const assert = require("node:assert/strict");
const {accountTrial,requestedDuration,trialReceipt,TRIAL_MS,uidKey} = require("./trial");
const db = () => {
  const values = new Map();
  let writes = 0;
  const snapshot = id => ({exists:values.has(id),data:()=>values.get(id)});
  return {values,writes:()=>writes,
    collection: name => ({doc:id=>({id:name+"/"+id,get:async()=>snapshot(name+"/"+id)})}),
    runTransaction: fn=>fn({get:async ref=>snapshot(ref.id),create:(ref,data)=>{
      assert(!values.has(ref.id)); values.set(ref.id,data); writes++;
    }})};
};

test("duration is 7 days at most and never restarts the remaining guest trial", () => {
  const now=1000;
  assert.equal(requestedDuration(now,Number.MAX_SAFE_INTEGER),TRIAL_MS);
  assert.equal(requestedDuration(now,TRIAL_MS,now+200),200);
  assert.equal(requestedDuration(now,300),300);
  assert.throws(()=>requestedDuration(now,0));
  assert.throws(()=>requestedDuration(now,100,now));
});
test("status is read-only and the first verified account grant is immutable", async () => {
  const store=db(), start=1_000_000;
  const never=await accountTrial(store,"uid-1","status",{},start);
  assert.deepEqual(never,{uid:"uid-1",source:"trial",state:"TRIAL",eligible:false,verifiedAt:start,offlineExpiresAt:0,expiresAt:0});
  assert.equal(store.writes(),0);
  const grant=await accountTrial(store,"uid-1","start",{remainingMs:2*60*60*1000},start);
  assert.equal(grant.offlineExpiresAt,start+2*60*60*1000);
  assert.equal(grant.expiresAt,start+5*60*1000);
  assert.equal(store.values.get("premiumTrials/"+uidKey("uid-1")).startedAt,start);
  assert.equal((await accountTrial(store,"uid-2","status",{},start)).eligible,false);
  const again=await accountTrial(store,"uid-1","start",{},start+1);
  assert.equal(again.offlineExpiresAt,grant.offlineExpiresAt);
  const expired=await accountTrial(store,"uid-1","start",{},grant.offlineExpiresAt);
  assert.equal(expired.eligible,false);
  assert.equal(expired.expiresAt,0);
  assert.equal(expired.offlineExpiresAt,grant.offlineExpiresAt);
  assert.equal(store.writes(),1);
  assert.throws(()=>trialReceipt("x",start,{startedAt:start,expiresAt:start+TRIAL_MS+1}));
});
