# Firebase Firestore Setup for Chat App

## Firestore Indexes (Optional)

The app now uses client-side sorting to avoid complex Firestore indexes. However, if you want to optimize performance for large numbers of chats, you can create the following index:

### Optional Index for Chats Query
- **Collection**: `chats`
- **Fields**:
  - `users.{userId}` (Ascending)

### How to Create the Index (if needed):
1. Go to Firebase Console → Firestore Database → Indexes
2. Click "Create Index"
3. Select Collection: `chats`
4. Add field: `users.{userId}`, Order: Ascending
5. Click "Create"

**Note**: The app will work without this index, but it may be slower with many chats.

## Database Structure

### Chats Collection
```
chats/{chatId}
├── chatId: String
├── users: Map<String, Boolean>
├── lastMessage: String
├── lastMessageTime: Long
└── timestamp: Long
```

### Messages Subcollection
```
chats/{chatId}/messages/{messageId}
├── senderId: String
├── message: String
└── timestamp: Long
```

### Requests Collection
```
requests/{requestId}
├── requestId: String
├── fromUid: String
├── fromEmail: String
├── toUid: String
├── toEmail: String
├── status: String ("pending", "accepted", "declined")
└── timestamp: Long
```

## Features Implemented

✅ **Request Accept Feature**: When a user accepts a chat request, a new chat is automatically created and the user is navigated to the chat screen.

✅ **Recent Chat Updates**: The chat list automatically updates in real-time when new messages are sent, and chats are sorted by the most recent message time.

✅ **Timestamp Display**: Each chat item shows a formatted timestamp (e.g., "2m ago", "1h ago", "3d ago").

✅ **Real-time Chat List**: The chat list uses Firestore listeners to update automatically when new messages arrive.

✅ **Proper Chat Creation**: Chats are created with consistent IDs and proper user mapping when requests are accepted.
