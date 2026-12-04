/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.cgtpropertydisposals.models.address

import cats.Eq
import cats.syntax.eq.*
import play.api.libs.json.{Json, JsonValidationError, OFormat, OWrites, Reads}
import uk.gov.hmrc.cgtpropertydisposals.models.address.Country.CountryCode
import scala.io.Source

final case class Country(
  code: CountryCode
)

object Country {

  val uk: Country = Country("GB")

  private val reads: Reads[Country] = Json
    .reads[Country]
    .filter(JsonValidationError("Invalid country"))(_.code.length == 2)

  private val writes: OWrites[Country] = Json.writes[Country]

  implicit val countryFormat: OFormat[Country] = OFormat(reads, writes)

  type CountryCode = String

  val countryCodes: List[CountryCode] = {
    val source = Source.fromInputStream(
      getClass.getResourceAsStream("/resources/countries.txt")
    )
    try source.getLines().toList
    finally source.close()
  }

  implicit class CountryOps(private val c: Country) extends AnyVal {
    def isUk(): Boolean = c === Country.uk
  }

  implicit val eq: Eq[Country] = Eq.fromUniversalEquals
}
