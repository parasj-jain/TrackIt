package com.paras.trackit.core.network

import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.network.models.CreateBudgetRequestModel
import com.paras.trackit.core.network.models.CreateCategoryRequest
import com.paras.trackit.core.network.models.CreateTagRequest
import com.paras.trackit.core.network.models.CreateTransactionRequest
import com.paras.trackit.data.models.BudgetResponseModel
import com.paras.trackit.data.models.BudgetsResponseModel
import com.paras.trackit.data.models.CategoryDetailResponseModel
import com.paras.trackit.data.models.CategoryResponseModel
import com.paras.trackit.data.models.CreateCategoryPageResponseModel
import com.paras.trackit.data.models.CreatePaymentMethodRequestModel
import com.paras.trackit.data.models.CreateTransactionResponse
import com.paras.trackit.data.models.DashboardPageResponseModel
import com.paras.trackit.data.models.FilterResponseModel
import com.paras.trackit.data.models.InsightPageResponseModel
import com.paras.trackit.data.models.Meta
import com.paras.trackit.data.models.PaymentMethodResponseModel
import com.paras.trackit.data.models.TagResponseModel
import com.paras.trackit.data.models.TransactionAddResponseModel
import com.paras.trackit.data.models.TransactionResponseModel
import com.paras.trackit.data.models.UpdatePreferenceRequestModel
import com.paras.trackit.data.models.UserProfileResponseModel
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiEndPoint {

    @POST("/api/v1/transactions")
    suspend fun createTransaction(@Body createTransactionRequest: CreateTransactionRequest) :
            ApiResponse<CreateTransactionResponse, Any>

    @PATCH("/api/v1/transactions/{transactionId}")
    suspend fun updateTransaction(
        @Path("transactionId") transactionId: String,
        @Body createTransactionRequest: CreateTransactionRequest
    ):
            ApiResponse<CreateTransactionResponse, Any>

    @GET("/api/v1/transactions")
    suspend fun fetchTransactions(
        @Query("from") from: Long?,
        @Query("to") to: Long?,
        @Query("minAmount") minAmount: Double?,
        @Query("maxAmount") maxAmount: Double?,
        @Query("type") selectedTypes: String?,
        @Query("paymentMethodIds") selectedPaymentMethods: String?,
        @Query("categoryIds") selectedCategoryIds: String?,
        @Query("tagIds") tags: String?,
        @Query("query") query: String? = null,
        @Query("offset") offset: Int,
        @Query("limit") limit: Int
    ): ApiResponse<List<TransactionResponseModel>, Meta>

    @GET("/api/v1/transactions/{transactionId}")
    suspend fun fetchTransaction(
        @Path("transactionId") transactionId: String
    ): ApiResponse<TransactionResponseModel, Any>

    @DELETE("/api/v1/transactions/{transactionId}")
    suspend fun deleteTransaction(
        @Path("transactionId") transactionId: String
    ): ApiResponse<Any, Any>

    @GET("/api/v1/categories")
    suspend fun fetchAllCategories(): ApiResponse<List<CategoryResponseModel>, Any>

    @GET("/api/v1/categories/with-transactions")
    suspend fun fetchAllCategoriesWithTransaction(): ApiResponse<List<CategoryResponseModel>, Any>

    @POST("/api/v1/categories")
    suspend fun createCategory(@Body createCategoryRequest: CreateCategoryRequest): ApiResponse<CategoryResponseModel, Any>

    @GET("/api/v1/pages/dashboard")
    suspend fun fetchDashboardPageData(): ApiResponse<DashboardPageResponseModel, Any>

    @GET("/api/v1/pages/transaction/add")
    suspend fun fetchTransactionAddPageData(): ApiResponse<TransactionAddResponseModel, Any>

    @GET("/api/v1/page/category/create")
    suspend fun fetchCategoryCreatePageData(): ApiResponse<CreateCategoryPageResponseModel, Any>

    @GET("/api/v1/transactions/filters")
    suspend fun fetchTransactionFilters(): ApiResponse<FilterResponseModel, Any>

    @GET("/api/v1/categories/{categoryId}")
    suspend fun fetchCategoryById(@Path("categoryId") categoryId: String): ApiResponse<CategoryResponseModel, Any>

    @PATCH("/api/v1/categories/{categoryId}")
    suspend fun updateCategoryById(
        @Path("categoryId") categoryId: String,
        @Body createCategoryRequest: CreateCategoryRequest
    ): ApiResponse<CategoryResponseModel, Any>

    @DELETE("/api/v1/categories/{categoryId}")
    suspend fun deleteCategoryById(
        @Path("categoryId") categoryId: String
    ): ApiResponse<Any, Any>

    @GET("/api/v1/pages/category/{categoryId}")
    suspend fun fetchCategoryPageById(@Path("categoryId") categoryId: String): ApiResponse<CategoryDetailResponseModel, Any>

    @POST("/api/v1/payment-methods")
    suspend fun createPaymentMethod(
        @Body createPaymentMethodRequestModel: CreatePaymentMethodRequestModel
    ): ApiResponse<PaymentMethodResponseModel, Any>

    @PATCH("/api/v1/payment-methods/{paymentMethodId}")
    suspend fun updatePaymentMethod(
        @Path("paymentMethodId") paymentMethodId: String,
        @Body createPaymentMethodRequestModel: CreatePaymentMethodRequestModel
    ): ApiResponse<PaymentMethodResponseModel, Any>

    @DELETE("/api/v1/payment-methods/{paymentMethodId}")
    suspend fun deletePaymentMethod(
        @Path("paymentMethodId") paymentMethodId: String
    ): ApiResponse<Any, Any>

    @GET("/api/v1/payment-methods")
    suspend fun fetchAllPaymentMethods(): ApiResponse<List<PaymentMethodResponseModel>, Any>

    @GET("/api/v1/payment-methods/{paymentMethodId}")
    suspend fun getPaymentMethod(
        @Path("paymentMethodId") paymentMethodId: String
    ): ApiResponse<PaymentMethodResponseModel, Any>

    @GET("/api/v1/pages/insights")
    suspend fun fetchInsightPage(
        @Query("period") period: String,
        @Query("date") date: Long
    ): ApiResponse<InsightPageResponseModel, Any>

    @GET("/api/v1/tags")
    suspend fun fetchTags(): ApiResponse<List<TagResponseModel>, Any>

    @POST("/api/v1/tags")
    suspend fun createTag(@Body createTagRequest: CreateTagRequest): ApiResponse<TagResponseModel, Any>

    @PATCH("/api/v1/tags/{tagId}")
    suspend fun updateTag(
        @Path("tagId") tagId: String,
        @Body createTagRequest: CreateTagRequest
    ): ApiResponse<TagResponseModel, Any>

    @DELETE("/api/v1/tags/{tagId}")
    suspend fun deleteTag(@Path("tagId") tagId: String): ApiResponse<Any, Any>

    @POST("/api/v1/budgets")
    suspend fun createBudget(@Body budgetRequest: CreateBudgetRequestModel): ApiResponse<BudgetResponseModel, Any>

    @PUT("/api/v1/budgets/{budgetId}")
    suspend fun updateBudget(
        @Path("budgetId") budgetId: String,
        @Body budgetRequest: CreateBudgetRequestModel
    ): ApiResponse<BudgetResponseModel, Any>

    @GET("/api/v1/budgets")
    suspend fun fetchBudgets(): ApiResponse<BudgetsResponseModel, Any>

    @GET("/api/v1/budgets/previous")
    suspend fun fetchPreviousBudgets(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int
    ): ApiResponse<List<BudgetResponseModel>, Any>

    @GET("/api/v1/budgets/{budgetId}")
    suspend fun fetchBudget(@Path("budgetId") budgetId: String): ApiResponse<BudgetResponseModel, Any>

    @DELETE("/api/v1/budgets/{budgetId}")
    suspend fun deleteBudget(@Path("budgetId") budgetId: String): ApiResponse<Any, Any>

    @GET("/api/v1/users/me")
    suspend fun fetchUserProfile(): ApiResponse<UserProfileResponseModel, Any>

    @PATCH("/api/v1/users/me")
    suspend fun updateUserProfile(@Body profileRequest: UpdatePreferenceRequestModel): ApiResponse<Any, Any>
}