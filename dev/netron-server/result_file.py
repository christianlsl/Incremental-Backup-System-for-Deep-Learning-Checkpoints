from typing import TypeVar, Generic

T = TypeVar('T')

class Result(Generic[T]):
    """
    Generic result class for API responses
    """
    SUCCESS_CODE = "0"

    def __init__(self):
        self.code = ""
        self.message = ""
        self.data = None

    def is_success(self) -> bool:
        """
        Check if the result is successful
        """
        return self.code == self.SUCCESS_CODE

    # Chainable setters
    def set_code(self, code: str) -> 'Result[T]':
        self.code = code
        return self

    def set_message(self, message: str) -> 'Result[T]':
        self.message = message
        return self

    def set_data(self, data: T) -> 'Result[T]':
        self.data = data
        return self


class Results:
    @staticmethod
    def success() -> Result[None]:
        return Result().set_code(Result.SUCCESS_CODE)

    @staticmethod
    def success_with_data(data: T) -> Result[T]:
        return Result().set_code(Result.SUCCESS_CODE).set_data(data)

    @staticmethod
    def failure() -> Result[None]:
        return Result() \
            .set_code("B000001") \
            .set_message("系统执行出错")
    @staticmethod
    def failure_with_details(error_message: str) -> Result[None]:
        return Result() \
            .set_code("B000001") \
            .set_message(error_message)