package com.fubrihi3.negrak.data.sample

import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.domain.model.Friend

object SampleData {

    val friends: List<Friend> = listOf(
        Friend(id = 0, nameRes = R.string.friend_pip, tint = 0xFFFFB3C6),
        Friend(id = 1, nameRes = R.string.friend_bramble, tint = 0xFFC9A0DC),
        Friend(id = 2, nameRes = R.string.friend_mo, tint = 0xFFFFD36E),
        Friend(id = 3, nameRes = R.string.friend_juno, tint = 0xFF9FE3C8),
        Friend(id = 4, nameRes = R.string.friend_tassel, tint = 0xFFFFC8A2)
    )

    fun friendAt(id: Int): Friend = friends[((id % friends.size) + friends.size) % friends.size]
}
