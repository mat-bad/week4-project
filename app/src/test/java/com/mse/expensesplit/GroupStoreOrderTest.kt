package com.mse.expensesplit

import com.mse.expensesplit.data.GroupStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Test
import org.junit.runners.MethodSorters

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class GroupStoreOrderTest {

    @Before
    fun resetStore() {
        GroupStore.reset()
    }

    @Test
    fun createGroup_canBeFoundById() {
        val group = GroupStore.createGroup("Trip")

        assertNotNull(GroupStore.groupById(group.id))
    }

    @Test
    fun storeStartsEmpty() {
        assertEquals(0, GroupStore.allGroups().size)
    }
}
