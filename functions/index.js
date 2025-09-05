const functions = require("firebase-functions");
const admin = require("firebase-admin");
admin.initializeApp();

exports.onMessageCreated = functions
  .region("asia-southeast1")
  .firestore.document("chats/{cid}/messages/{mid}")
  .onCreate(async (snap) => {
    const msg = snap.data();
    const senderId = msg.senderId;
    const receiverId = msg.receiverId;
    const text = (msg.text || "").toString().slice(0, 120);
    if (!senderId || !receiverId || senderId === receiverId) return null;

    const senderDoc = await admin.firestore()
      .collection("users").doc(senderId).get();
    const senderName = senderDoc.get("displayName") || "Người lạ";

    const recvDoc = await admin.firestore()
      .collection("users").doc(receiverId).get();
    const tokensObj = recvDoc.get("fcmTokens") || {};
    const tokens = Object.keys(tokensObj).filter(Boolean);
    if (!tokens.length) return null;

    const res = await admin.messaging().sendEachForMulticast({
      tokens,
      data: {
        type: "chat",
        otherUid: senderId,
        otherName: senderName,
        text,
      },
      android: { priority: "high" },
    });

    const toDelete = [];
    res.responses.forEach((r, i) => {
      if (!r.success) {
        const t = tokens[i];
        toDelete.push(
          admin.firestore().collection("users").doc(receiverId)
            .update({ [`fcmTokens.${t}`]: admin.firestore.FieldValue.delete() }),
        );
      }
    });
    if (toDelete.length) await Promise.allSettled(toDelete);
    return null;
  });
