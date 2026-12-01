package com.paras.trackit.domain.categories

import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.CategoryDetailDomainModel
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.CategoryOverviewDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CategoryUseCasesTest {

    private val categoryRepository: CategoryRepository = mockk()

    private lateinit var createCategoryUseCase: CreateCategoryUseCase
    private lateinit var deleteCategoryUseCase: DeleteCategoryUseCase
    private lateinit var fetchCategoryDetailPageUseCase: FetchCategoryDetailPageUseCase
    private lateinit var fetchCategoryDetailUseCase: FetchCategoryDetailUseCase
    private lateinit var fetchCategoryListUseCase: FetchCategoryListUseCase
    private lateinit var updateCategoryUseCase: UpdateCategoryUseCase

    @Before
    fun setUp() {
        createCategoryUseCase = CreateCategoryUseCase(categoryRepository)
        deleteCategoryUseCase = DeleteCategoryUseCase(categoryRepository)
        fetchCategoryDetailPageUseCase = FetchCategoryDetailPageUseCase(categoryRepository)
        fetchCategoryDetailUseCase = FetchCategoryDetailUseCase(categoryRepository)
        fetchCategoryListUseCase = FetchCategoryListUseCase(categoryRepository)
        updateCategoryUseCase = UpdateCategoryUseCase(categoryRepository)
    }

    @Test
    fun `CreateCategoryUseCase delegates to categoryRepository`() = runTest {
        val categoryModel = CategoryDomainModel(
            id = "cat_1",
            name = "Groceries",
            type = "EXPENSE",
            iconUrl = "icon.png",
            totalAmount = "$100",
            description = "Groceries item"
        )
        val expected = Resource.Success(categoryModel)
        coEvery {
            categoryRepository.createCategory(
                "Groceries",
                "Weekly groceries",
                TransactionType.Expense
            )
        } returns expected

        val result = createCategoryUseCase("Groceries", "Weekly groceries", TransactionType.Expense)

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            categoryRepository.createCategory(
                "Groceries",
                "Weekly groceries",
                TransactionType.Expense
            )
        }
    }

    @Test
    fun `DeleteCategoryUseCase delegates to categoryRepository`() = runTest {
        val expected = Resource.Success(Unit)
        coEvery { categoryRepository.deleteCategory("cat_1") } returns expected

        val result = deleteCategoryUseCase("cat_1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { categoryRepository.deleteCategory("cat_1") }
    }

    @Test
    fun `FetchCategoryDetailPageUseCase delegates to categoryRepository`() = runTest {
        val detailModel = CategoryDetailDomainModel(
            overview = CategoryOverviewDomainModel(
                id = "cat_1",
                name = "Groceries",
                type = TransactionType.Expense.type,
                icon = "icon.png",
                description = "Groceries"
            ),
            graphData = emptyList(),
            budgets = emptyList()
        )
        val expected = Resource.Success(detailModel)
        coEvery { categoryRepository.getCategoryPageById("cat_1") } returns expected

        val result = fetchCategoryDetailPageUseCase("cat_1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { categoryRepository.getCategoryPageById("cat_1") }
    }

    @Test
    fun `FetchCategoryDetailUseCase delegates to categoryRepository`() = runTest {
        val categoryModel = CategoryDomainModel(
            id = "cat_1",
            name = "Groceries",
            type = "EXPENSE",
            iconUrl = "icon.png",
            totalAmount = "$100",
            description = "Groceries item"
        )
        val expected = Resource.Success(categoryModel)
        coEvery { categoryRepository.getCategoryById("cat_1") } returns expected

        val result = fetchCategoryDetailUseCase("cat_1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { categoryRepository.getCategoryById("cat_1") }
    }

    @Test
    fun `FetchCategoryListUseCase delegates to categoryRepository`() = runTest {
        val expected = Resource.Success(emptyList<CategoryDomainModel>())
        coEvery { categoryRepository.fetchAllCategoriesWithTransaction() } returns expected

        val result = fetchCategoryListUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { categoryRepository.fetchAllCategoriesWithTransaction() }
    }

    @Test
    fun `UpdateCategoryUseCase delegates to categoryRepository`() = runTest {
        val categoryModel = CategoryDomainModel(
            id = "cat_1",
            name = "Groceries Updated",
            type = "EXPENSE",
            iconUrl = "icon.png",
            totalAmount = "$100",
            description = "Updated"
        )
        val expected = Resource.Success(categoryModel)
        coEvery {
            categoryRepository.updateCategory(
                "cat_1",
                "Groceries Updated",
                "Updated",
                TransactionType.Expense
            )
        } returns expected

        val result =
            updateCategoryUseCase("cat_1", "Groceries Updated", "Updated", TransactionType.Expense)

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            categoryRepository.updateCategory(
                "cat_1",
                "Groceries Updated",
                "Updated",
                TransactionType.Expense
            )
        }
    }
}
